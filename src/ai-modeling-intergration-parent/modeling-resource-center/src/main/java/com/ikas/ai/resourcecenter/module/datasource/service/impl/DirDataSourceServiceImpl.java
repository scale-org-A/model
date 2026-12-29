package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.enums.FunctionalCatalogEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.OpenedEnum;
import com.ikas.ai.resourcecenter.module.datasource.handler.DirDataSourceHandler;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DirDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.DirDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import com.ikas.ai.resourcecenter.utils.ConstUtil;
import com.ikas.ai.utils.AuthUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: wx
 * @date: 2023/7/13 14:57
 * @version: V1.0
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class DirDataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements DirDataSourceService {

    @Value("${datasource.insert.batch.size:500}")
    private int insertBatchSize;

    @Value("${datasource.upload.size.limit:524288000}")
    private long uploadSizeLimit;

    @Value("${spring.clickhouse.datasource.database:default}")
    private String databaseName;

    @Value("${spring.clickhouse.datasource.cluster:cluster_ai_model}")
    private String clickhouseCluster;

    @Value("${datasource.dir.bigfile.size:104857600}")
    private long bigFileThreshold;

    static {
        //ZipInputStreamZipEntrySource.setThresholdBytesForTempFiles(1024 * 1024 * 100);
    }
    
    @Resource
    private MeteService meteService;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private ClickhouseDAO clickhouseDAO;
    @Resource
    private DirDataSourceHandler dirDataSourceHandler;


    /**
     * 新版新增和修改接口
     * @param dirDataSourceDTO
     * @return
     */
    @Override
    public DataSourceVO<DirDataSource> addDirAllFileInfo(DirDataSourceAddOrUpdateDTO dirDataSourceDTO) {
        long startTime = System.currentTimeMillis();
        long id = IdWorker.getId();
        Long tenantId = AuthUtil.getTenantId();
        Long userId = AuthUtil.getUserId();
        List<DirDataSourceAddOrUpdateDTO.MinioObject> listObject = dirDataSourceDTO.getListObject();
        String bucketName = listObject.get(0).getBucket();

        //是否写入数据库，不为空则表示写入数据库
        String tableName = dirDataSourceDTO.getTableName();
        if (StrUtil.isNotBlank(tableName)) {
            if (!ConstUtil.TABLE_PATTERN.matcher(tableName).matches()) {
                throw new BusinessException("新增Dir数据源：表名称不能以数字开头，并且只能包含字母数字下划线");
            }

            if (Objects.equals(dirDataSourceDTO.getMergeType(), 1) && !Objects.equals(dirDataSourceDTO.getDistinct(), 1)) {
                throw new BusinessException("新增Dir数据源：写数据库distinct必须为1");
            }

            if (clickhouseDAO.checkIfExistsTable(tableName) == 1) {
                throw new BusinessException("新增Dir数据源：写数据库表已经存在");
            }
        }
        List<String> types =  listObject.stream().map(DirDataSourceAddOrUpdateDTO.MinioObject::getExt).collect(Collectors.toList());
        String dirPath = String.format("%d/%s/%s/%d/%d/", tenantId, FunctionalCatalogEnum.datasource.name(), DataSourceTypeEnum.DIR.name(), userId, id);
        try {
            String clusterTableName = null;
            String localTableName = null;
            JSONObject jsonObject = new JSONObject();
            // 合并文件
            if(dirDataSourceDTO.getMerge() == 1){
                jsonObject =  dirDataSourceHandler.mergeCSVAndXLSX(id, dirDataSourceDTO, types, dirPath, dirDataSourceDTO.getDirExtType());
                // 写数据库
                if (CollUtil.isNotEmpty(listObject) && StrUtil.isNotBlank(dirDataSourceDTO.getTableName())) {
                    clusterTableName = dirDataSourceDTO.getTableName();
                    localTableName = DSUtil.getLocalTableName(dirDataSourceDTO.getTableName());
                    //将合并后文件数据写入数据库
                    writeDatabase(jsonObject, clusterTableName, localTableName);
                }
            }
            // 保存数据源
            DirDataSource dirDataSource = new DirDataSource();
            dirDataSource.setPathPrefix(bucketName);
            dirDataSource.setDirPath(dirPath);
            dirDataSource.setMerge(dirDataSourceDTO.getMerge());
            dirDataSource.setMergeType(dirDataSourceDTO.getMergeType());
            dirDataSource.setMergeFileObject(jsonObject.getString("objectName"));
            dirDataSource.setDistinct(dirDataSourceDTO.getDistinct());
            //存放的是各个子文件的objectName
            List<String> list = listObject.stream().map(DirDataSourceAddOrUpdateDTO.MinioObject::getObjectName).collect(Collectors.toList());
            dirDataSource.setFiles(list.stream().toArray(String[]::new));
            List<String> names = listObject.stream().map(item -> {
                String objectName = item.getObjectName();
                objectName = objectName.substring(objectName.lastIndexOf("/") + 1);
                return objectName;
            }).collect(Collectors.toList());
            dirDataSource.setFileNames(names.stream().toArray(String[]::new));
            dirDataSource.setClusterTableName(clusterTableName);
            dirDataSource.setLocalTableName(localTableName);

            // 将目录下的文件类型存入fileTypes属性中
            List<String> fileTypes = dirDataSourceDTO.getListObject().stream().map(DirDataSourceAddOrUpdateDTO.MinioObject::getExt).collect(Collectors.toList());
            dirDataSource.setFileTypes(fileTypes);

            DataSource dataSource = new DataSource();
            BeanUtils.copyProperties(dirDataSourceDTO, dataSource);
            dataSource.setId(id);
            dataSource.setType(DataSourceTypeEnum.DIR);
            dataSource.setExtend(dirDataSourceDTO.getListObject().size() + "");
            dataSource.setConfig(JSONObject.toJSONString(dirDataSource));
            save(dataSource);

            log.info("新增Dir数据源耗时：{}", System.currentTimeMillis() - startTime);
            return trans(dataSource, dirDataSource);
        } catch (Exception e) {
            // 删除表
            if (StrUtil.isNotBlank(dirDataSourceDTO.getTableName())) {
                clickhouseDAO.dropTable(dirDataSourceDTO.getTableName(), clickhouseCluster);
                clickhouseDAO.dropTable(DSUtil.getLocalTableName(dirDataSourceDTO.getTableName()), clickhouseCluster);
            }
            if (e instanceof BadSqlGrammarException) {
                throw new RuntimeException("新增Dir数据源异常：合并的文件列数量不一致", e);
            }
            throw new RuntimeException("新增Dir数据源异常", e);
        }
    }

    @Override
    public DataSourceVO<DirDataSource> addDirDataSource(DirDataSourceDTO dto) {
        long start = System.currentTimeMillis();
        long id = IdWorker.getId();
        Long tenantId = AuthUtil.getTenantId();
        Long userId = AuthUtil.getUserId();
        String bucketName = tenantId.toString();

        // 校验参数
        MultipartFile[] fileParts = dto.getFilePart();
        for (MultipartFile filePart : fileParts){
            if (filePart==null || filePart.isEmpty()) {
                throw new BusinessException("目录包含空文件，请删除空文件后再上传");
            }
        }
        String[] types = checkAndReturnTypes(dto);

        if (dto.getFileSize() > uploadSizeLimit * 5) {
            throw new BusinessException("新增Dir数据源：文件总大小不能超过" + (uploadSizeLimit * 5 / 1024 / 1024) + "MB");
        }

        // 合并文件
        File mergedFile;
        if (dto.getFileSize() >= bigFileThreshold) {
            mergedFile = mergeBigCSVAndXLSX(id, dto, types);
        } else {
            mergedFile = mergeSmallCSVAndXLSX(id, dto, types);
        }

        String dirPath = String.format("%d/%s/%s/%d/", userId, FunctionalCatalogEnum.datasource.name(), DataSourceTypeEnum.DIR.name(), id);
        try {

            // 写数据库
            String clusterTableName = null;
            String localTableName = null;
            if (mergedFile != null && StrUtil.isNotBlank(dto.getTableName())) {
                clusterTableName = dto.getTableName();
                localTableName = DSUtil.getLocalTableName(dto.getTableName());
                writeDatabase(mergedFile, clusterTableName, localTableName);
            }

            // 上传文件
            String[] files = uploadFiles(id, dto, mergedFile, bucketName, dirPath);

            // 保存数据源
            DirDataSource dirDataSource = new DirDataSource();
            dirDataSource.setPathPrefix(bucketName);
            dirDataSource.setDirPath(dirPath);
            dirDataSource.setMerge(dto.getMerge());
            dirDataSource.setMergeType(dto.getMergeType());
            dirDataSource.setDistinct(dto.getDistinct());
            dirDataSource.setFiles(files);
            dirDataSource.setFileNames(null);
            dirDataSource.setClusterTableName(clusterTableName);
            dirDataSource.setLocalTableName(localTableName);

            // 将目录下的文件类型存入fileTypes属性中
            List<String> fileTypes = Arrays.stream(dto.getFilePart()).map(file -> {
                String fileType = DSUtil.getFileType(file);
                return fileType;
            }).collect(Collectors.toList());
            dirDataSource.setFileTypes(fileTypes);

            DataSource dataSource = new DataSource();
            BeanUtils.copyProperties(dto, dataSource, "id", "filePart");
            dataSource.setType(DataSourceTypeEnum.DIR);
            dataSource.setId(id);
            dataSource.setExtend(dto.getFilePart().length + "");
            dataSource.setConfig(JSONObject.toJSONString(dirDataSource));
            save(dataSource);

            log.info("新增Dir数据源耗时：{}", System.currentTimeMillis() - start);
            return trans(dataSource, dirDataSource);
        } catch (Exception e) {
            // 删除目录
            myMinioClient.removeDir(bucketName, dirPath);
            // 删除表
            if (StrUtil.isNotBlank(dto.getTableName())) {
                clickhouseDAO.dropTable(dto.getTableName(), clickhouseCluster);
                clickhouseDAO.dropTable(DSUtil.getLocalTableName(dto.getTableName()), clickhouseCluster);
            }
            if (e instanceof BadSqlGrammarException) {
                throw new RuntimeException("新增Dir数据源异常：合并的文件列数量不一致", e);
            }
            throw new RuntimeException("新增Dir数据源异常", e);
        } finally {
            // 删除临时文件
            if (mergedFile != null && !mergedFile.delete()) {
                throw new BusinessException("新增Dir数据源，删除临时文件异常：" + mergedFile.getAbsolutePath());
            }
        }
    }

    @Override
    public DataSourceVO<DirDataSource> addDirDataSource2(DirDataSourceDTO dto) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("check");
        
        stopWatch.stop();

        stopWatch.start("upload");
        stopWatch.stop();

        stopWatch.start("merge");
        stopWatch.stop();

        stopWatch.start("sync");
        stopWatch.stop();
        return null;
    }

    private String[] checkAndReturnTypes(DirDataSourceDTO dto) {
        if (dto.getMerge() == 1) {
            if (dto.getMergeType() == null) {
                throw new BusinessException("新增Dir数据源：合并类型不能为空");
            }

            MultipartFile[] fileParts = dto.getFilePart();
            if (fileParts.length < 2) {
                throw new BusinessException("新增Dir数据源：文件数必须大于1才能合并");
            }

            String[] types = new String[fileParts.length];
            long fileSize = 0;
            for (int i = 0; i < fileParts.length; i++) {
                MultipartFile filePart = fileParts[i];
                String type = DSUtil.getFileType(filePart);
                if (!"csv".equals(type)) {
                    throw new BusinessException("新增Dir数据源：只支持csv格式进行合并, 当前文件格式：" + type);
                }
                types[i] = type;
                fileSize += filePart.getSize();
            }
            // 校验数据库表是否存在
            if (StrUtil.isNotBlank(dto.getTableName())) {
                if (!ConstUtil.TABLE_PATTERN.matcher(dto.getTableName()).matches()) {
                    throw new BusinessException("新增Dir数据源：表名称不能以数字开头，并且只能包含字母数字下划线");
                }

                if (Objects.equals(dto.getMergeType(), 1) && !Objects.equals(dto.getDistinct(), 1)) {
                    throw new BusinessException("新增Dir数据源：写数据库distinct必须为1");
                }

                if (clickhouseDAO.checkIfExistsTable(dto.getTableName()) == 1) {
                    throw new BusinessException("新增Dir数据源：写数据库表已经存在");
                }
            }
            dto.setFileSize(fileSize);
            return types;
        } else {
            long fileSize = 0;
            MultipartFile[] fileParts = dto.getFilePart();
            for (MultipartFile filePart : fileParts) {
                fileSize += filePart.getSize();
            }
            dto.setFileSize(fileSize);
        }
        return null;
    }

    private File mergeBigCSVAndXLSX(long id, DirDataSourceDTO dto, String[] types) {
        if (!Objects.equals(dto.getMerge(), 1)) return null;

        MultipartFile[] fileParts = dto.getFilePart();
        InputStream[] ins = new InputStream[fileParts.length];
        String[] titleArr = new String[fileParts.length + 1];
        titleArr[0] = "DATETIME";
        try {
            for (int i = 0; i < fileParts.length; i++) {
                MultipartFile partFile = fileParts[i];
                ins[i] = partFile.getInputStream();
                titleArr[i + 1] = FileUtil.mainName(partFile.getOriginalFilename());
            }
            File mergedFile = File.createTempFile("tempMergeFile_" + id, ".csv");
            log.info("新增Dir数据源, 临时合并文件本地地址：{}", mergedFile.getAbsolutePath());
            if (Objects.equals(dto.getMergeType(), 2)) {
                DSUtil.mergeBigXlsxOrCsv(ins, types, mergedFile, titleArr);
            } else {
                DSUtil.mergeBigXlsxOrCsv(ins, types, mergedFile, null);
            }
            return mergedFile;
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：合并文件异常", e);
        } finally {
            for (InputStream is : ins) {
                try {
                    if (is != null) is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private File mergeSmallCSVAndXLSX(long id, DirDataSourceDTO dto, String[] types) {
        if (!Objects.equals(dto.getMerge(), 1)) return null;

        List<BufferedReader> bufferedReaders = new ArrayList<>();
        List<InputStream> inputStreams = new ArrayList<>();
        List<Workbook> workbooks = new ArrayList<>();

        try {
            MultipartFile[] fileParts = dto.getFilePart();
            Iterator[] iterators = new Iterator[fileParts.length];
            String[] cellArr = new String[fileParts.length + 1];
            cellArr[0] = "DATETIME";
            for (int i = 0; i < fileParts.length; i++) {
                MultipartFile filePart = fileParts[i];
                cellArr[i + 1] = FileUtil.mainName(filePart.getOriginalFilename());
                // 获取标题行
                if ("csv".equals(types[i])) {
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(filePart.getInputStream(), "GBK"));
                    bufferedReaders.add(bufferedReader);
                    iterators[i] = bufferedReader.lines().iterator();
                } else {
                    InputStream inputStream = filePart.getInputStream();
                    Workbook workbook = WorkbookFactory.create(inputStream);
                    inputStreams.add(inputStream);
                    workbooks.add(workbook);
                    Sheet sheet = workbook.getSheetAt(0);
                    iterators[i] = sheet.rowIterator();
                }
            }

            File mergedFile = File.createTempFile("tempMergeFile_" + id, ".csv");
            log.info("新增Dir数据源, 临时合并文件本地地址：{}", mergedFile.getAbsolutePath());
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(mergedFile))) {
                if (Objects.equals(dto.getMergeType(), 2)) {
                    // 写标题行
                    writer.write(ArrayUtil.join(cellArr, ","));
                    writer.write("\r\n");
                    cellArr[0] = null;

                    // 写数据行
                    boolean hasRemainingLines = true;
                    while (hasRemainingLines) {
                        hasRemainingLines = false;
                        for (int i = 0; i < iterators.length; i++) {
                            hasRemainingLines |= dirDataSourceHandler.writeCell(cellArr, iterators[i], i);
                        }
                        if (hasRemainingLines) {
                            writer.write(ArrayUtil.join(cellArr, ","));
                            writer.write("\r\n");
                            cellArr[0] = null;
                        }
                    }
                } else {
                    // 写标题行
                    Set<Integer> repeats = new HashSet<>();
                    List<String> titles = new ArrayList<>(256);
                    int[] initIdx = new int[iterators.length];
                    boolean hasRemainingLines = dirDataSourceHandler.readTitleCells(iterators, initIdx, titles, repeats);
                    if (hasRemainingLines) {
                        String[] cells = titles.toArray(new String[0]);
                        String line = dirDataSourceHandler.getMergeFileLine(cells, repeats, dto.getDistinct());
                        writer.write(line);
                        writer.write("\r\n");

                        // 写数据行
                        while (hasRemainingLines) {
                            Arrays.fill(cells, "");
                            hasRemainingLines = dirDataSourceHandler.readDataCells(iterators, initIdx, cells);
                            if (hasRemainingLines) {
                                line = dirDataSourceHandler.getMergeFileLine(cells, repeats, dto.getDistinct());
                                writer.write(line);
                                writer.write("\r\n");
                            }
                        }
                    }
                }
            }
            return mergedFile;
        } catch (IOException e) {
            throw new RuntimeException("新增Dir数据源：合并文件异常", e);
        } finally {
            for (BufferedReader reader : bufferedReaders) {
                try {
                    reader.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭reader异常", e);
                }
            }
            for (Workbook workbook : workbooks) {
                try {
                    workbook.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭workbook异常", e);
                }
            }
            for (InputStream inputStream : inputStreams) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    log.error("新增Dir数据源：关闭inputStream异常", e);
                }
            }
        }
    }

    private String[] uploadFiles(long id, DirDataSourceDTO dto, File mergedFile, String bucketName, String dirPath) {
        long start = System.currentTimeMillis();
        log.info("上传Dir数据源文件：{}", dirPath);
        MultipartFile[] fileParts = dto.getFilePart();
        // 上传Dir数据源相关文件
        // 封装文件路径：用户ID/功能目录/数据源类型/数据源ID/原始文件/
        boolean uploadOriginalFile = Objects.equals(dto.getUploadOriginalFile(), 1);
        boolean uploadMergeFile = Objects.equals(dto.getUploadMergeFile(), 1) && mergedFile != null;
        int size = uploadOriginalFile ? fileParts.length : 0;
        size = uploadMergeFile ? size + 1 : size;

        String[] files = new String[size];
        if (uploadOriginalFile) {
            for (int i = 0; i < fileParts.length; i++) {
                MultipartFile filePart = fileParts[i];
                String fileName = FileUtil.getName(filePart.getOriginalFilename());
                files[i] = fileName;
                String fileUploadPath = String.format("%s%s", dirPath, fileName);
                uploadFile(bucketName, fileUploadPath, filePart);
            }
        }

        // 上传合并文件
        if (uploadMergeFile) {
            String mergeFileName = id + ".csv";
            String fileUploadPath = String.format("%s%s", dirPath, mergeFileName);
            uploadFile(bucketName, fileUploadPath, mergedFile);
            files[files.length - 1] = mergeFileName;
        }
        log.info("上传Dir数据源文件Finish：{}, {}", System.currentTimeMillis() - start, dirPath);
        return files;
    }

    /**
     * 将csv和excel文件写入数据库
     * @param jsonObject
     * @param clusterTableName
     * @param localTableName
     */
    private void writeDatabase(JSONObject jsonObject, String clusterTableName, String localTableName) {
        // 写数据库
        try {
            long start = System.currentTimeMillis();
            String ext = jsonObject.getString("ext");
            if(StrUtil.isBlankIfStr(ext)){
                throw new BusinessException("合并后数据为空，请检查");
            }
            //处理csv文件
            if(ext.contains("csv")){
                DSUtil.writeCSV2Database(clickhouseDAO, jsonObject, clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
            }
            //处理xls和xlsx文件
            if(ext.contains("xls")){
                DSUtil.writeExcel2Database(clickhouseDAO, jsonObject, clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
            }
            log.info("Dir数据源：写数据库 {}, {}", System.currentTimeMillis() - start, clusterTableName);
        } catch (Exception e) {
            throw new BusinessException("新增Dir数据源：写数据库异常", e);
        }
    }

    private void writeDatabase(File mergedFile, String clusterTableName, String localTableName) {
        // 写数据库
        try {
            long start = System.currentTimeMillis();
            log.info("Dir数据源：写数据库 {}", clusterTableName);
            DSUtil.writeCSV2Database(clickhouseDAO, mergedFile, clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
            log.info("Dir数据源：写数据库 {}, {}", System.currentTimeMillis() - start, clusterTableName);
        } catch (Exception e) {
            throw new BusinessException("新增Dir数据源：写数据库异常", e);
        }
    }

    @Override
    @DSTransactional
    public DataSourceVO<DirDataSource> deleteDirDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("删除Dir数据源：数据源不存在");
        }
        if (Objects.nonNull(dataSource.getUseState()) && OpenedEnum.isOpened(dataSource.getUseState())) {
            throw new BusinessException("目录启用中，无法删除！！！");
        }

        // 删除权限表关联信息
        DSUtil.removeDSAuthorization(id);

        log.info("删除Dir数据源：{}", JSONObject.toJSONString(dataSource));
        removeById(id);

        DirDataSource dirDataSource = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);

        // 删除clickhouse表
        if (StrUtil.isNotBlank(dirDataSource.getLocalTableName())) {
            clickhouseDAO.dropTable(dirDataSource.getLocalTableName(), clickhouseCluster);
            clickhouseDAO.dropTable(dirDataSource.getClusterTableName(), clickhouseCluster);
        }
        // 删除上传的文件
        myMinioClient.removeDir(dirDataSource.getPathPrefix(), dirDataSource.getDirPath());

        //取消测点关联
        meteService.cancelAssociate(id);
        return trans(dataSource, dirDataSource);
    }

    @Override
    public DataSourceVO<DirDataSource> updateDirDataSource(DataSourceDTO<?> dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("修改Dir数据源：Dir数据源不存在");
        }

        String oldDataSource = JSONObject.toJSONString(dataSource);
        dataSource.setName(dto.getName());
        dataSource.setRemark(dto.getRemark());
        dataSource.setUseState(dto.getUseState());
        String newDataSource = JSONObject.toJSONString(dataSource);
        log.info("Dir数据源：{} --> {}", oldDataSource, newDataSource);

        updateById(dataSource);
        return trans(dataSource);
    }

    @Override
    public DataSourceVO<DirDataSource> getDirDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("查看Dir数据源不存在");
        }
        return trans(dataSource);
    }


    private void uploadFile(String bucketName, String fileUploadPath, MultipartFile filePart) {
        try (InputStream is = filePart.getInputStream()) {
            myMinioClient.uploadFile(bucketName, fileUploadPath, is);
        } catch (Exception e) {
            throw new RuntimeException("新增Dir数据源：文件上传异常", e);
        }
    }

    private void uploadFile(String bucketName, String fileUploadPath, File file) {
        try (InputStream is = Files.newInputStream(file.toPath())) {
            myMinioClient.uploadFile(bucketName, fileUploadPath, is);
        } catch (Exception e) {
            throw new RuntimeException("新增Dir数据源：文件上传异常", e);
        }
    }

    private DataSourceVO<DirDataSource> trans(DataSource dataSource) {
        DirDataSource config = JSONObject.parseObject(dataSource.getConfig(), DirDataSource.class);
        return trans(dataSource, config);
    }

    private DataSourceVO<DirDataSource> trans(DataSource dataSource, DirDataSource fileDataSource) {
        DataSourceVO<DirDataSource> dsVO = new DataSourceVO<>();
        BeanUtils.copyProperties(dataSource, dsVO);
        dsVO.setId(dataSource.getId());
        dsVO.setConfig(fileDataSource);
        return dsVO;
    }

}
