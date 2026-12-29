package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.CharsetDetector;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.command.LocalCommand;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.miniIO.config.MinioProperties;
import com.ikas.ai.common.miniIO.enums.FunctionalCatalogEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.OpenedEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DirDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.FileDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.FileDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import com.ikas.ai.resourcecenter.utils.ConstUtil;
import com.ikas.ai.resourcecenter.utils.ThreadPoolUtil;
import com.ikas.ai.utils.AuthUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @desc: 文件类型数据源 service
 * @author: wx
 * @date: 2023/7/7 18:26
 * @version: V1.0
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class FileDataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements FileDataSourceService {
    private static final Set<String> SUPPORT_FILE_TYPE = CollUtil.newHashSet("CSV", "ZIP", "RAR", "7Z");

    @Value("${datasource.insert.batch.size:3000}")
    private int insertBatchSize;

    @Value("${datasource.upload.size.limit:524288000}")
    private long uploadSizeLimit;

    @Value("${datasource.upload.csv.limit:104857600}")
    private long singleCSVLimit;

    @Value("${datasource.upload.local.path:/opt/upload/datasource}")
    private String uploadLocalPath;

    @Value("${spring.clickhouse.datasource.database:default}")
    private String databaseName;

    @Value("${spring.clickhouse.datasource.cluster:cluster_ai_model}")
    private String clickhouseCluster;

    @Resource
    private MinioProperties minioProperties;
    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private ClickhouseDAO clickhouseDAO;
    @Resource
    private MeteService meteService;




    /**
     * 新版新增或修改接口 -- modify by dbh
     * @param fileDataSourceAddOrUpdateDTO
     */
    @Override
    public DataSourceVO<FileDataSource> insertOrUpdate(FileDataSourceAddOrUpdateDTO dto) {
        String objectName = null;
        try {
            objectName = URLDecoder.decode(dto.getObjectName(), StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            throw new BusinessException("写入失败, " + e.getMessage());
        }
        InputStream inputstream = myMinioClient.getInputstream(dto.getBucket(), objectName);
        // 验证文件格式：支持7z、rar、zip、csv
        String ext = dto.getExt();
        if (StrUtil.isNotBlank(dto.getTableName())) {
            if (StrUtil.isNotBlank(ext) && !SUPPORT_FILE_TYPE.contains(ext.toUpperCase())) {
                throw new BusinessException("新增File数据源：不支持的文件类型 " + ext);
            }
            if (!ConstUtil.TABLE_PATTERN.matcher(dto.getTableName()).matches()) {
                throw new BusinessException("新增File数据源：表名称不能以数字开头，并且只能包含字母数字下划线");
            }
            if (clickhouseDAO.checkIfExistsTable(dto.getTableName()) == 1) {
                throw new BusinessException("新增File数据源：写数据库表已经存在");
            }
        }

        long id = IdWorker.getId();
        // 保存数据源信息
        DataSource dataSource = new DataSource();
        BeanUtils.copyProperties(dto, dataSource);
        dataSource.setType(DataSourceTypeEnum.FILE);
        dataSource.setId(id);
        dataSource.setSubType(ext);
        dataSource.setLinkState(0);
        if (StrUtil.isNotBlank(dto.getTableName())) {
            dataSource.setUseState(0);
            dataSource.setRemark("处理中");
        } else {
            dataSource.setUseState(GlobalConstants.STATUS_1);
        }
        String policyUrl = myMinioClient.getPolicyUrl(dto.getBucket(), dto.getObjectName());
        FileDataSource fileDataSource = new FileDataSource();
        fileDataSource.setClusterTableName(dto.getTableName());
        fileDataSource.setPathPrefix(dto.getBucket());
        fileDataSource.setFilePath(dto.getObjectName());
        fileDataSource.setLocalPath(policyUrl);
        fileDataSource.setRemark(dto.getRemark());
        dataSource.setConfig(JSONObject.toJSONString(fileDataSource));

        if(dto.getId() != null){
            updateById(dataSource);
        } else {
            save(dataSource);
        }

        // 设备文件数据源配置
        if (StrUtil.isNotBlank(dto.getTableName())) {
            fileDataSource.setWriteState(0);
            dataSource.setConfig(JSONObject.toJSONString(fileDataSource));
            updateById(dataSource);
            ThreadPoolUtil.DEFAULT_EXECUTOR.execute(new WriteDBTask(dataSource));
        } else {
            fileDataSource.setSyncState(1);
            dataSource.setUseState(1);
            dataSource.setRemark(fileDataSource.getRemark());
            dataSource.setConfig(JSONObject.toJSONString(fileDataSource));
            updateById(dataSource);
        }

        return trans(dataSource, fileDataSource);
    }

    @Override
    public DataSourceVO<FileDataSource> addFileDataSource(FileDataSourceDTO dto) {
        Long tenantId = AuthUtil.getTenantId();
        Long userId = AuthUtil.getUserId();
        String bucketName = tenantId.toString();
        long id = IdWorker.getId();

        // 检测写入表时的文件类型格式
        MultipartFile filePart = dto.getFilePart();

        if (filePart==null || filePart.isEmpty()) {
            throw new BusinessException("新增File数据源：文件不能为空");
        }

        if (filePart.getSize() > uploadSizeLimit) {
            throw new BusinessException("新增File数据源：文件大小不能超过" + (uploadSizeLimit / 1024 / 1024) + "MB");
        }

        String type = DSUtil.getFileType(filePart);
        if (StrUtil.isNotBlank(dto.getTableName())) {
            if (!"csv".equals(type)) {
                throw new BusinessException("新增File数据源：只支持csv文件写数据库");
            }
            if (!ConstUtil.TABLE_PATTERN.matcher(dto.getTableName()).matches()) {
                throw new BusinessException("新增File数据源：表名称不能以数字开头，并且只能包含字母数字下划线");
            }
            if (clickhouseDAO.checkIfExistsTable(dto.getTableName()) == 1) {
                throw new BusinessException("新增File数据源：写数据库表已经存在");
            }
        }

        String fileUploadPath = null;

        try {
            // 设备文件数据源配置
            FileDataSource fileDataSource = new FileDataSource();
            fileDataSource.setPathPrefix(bucketName);

            // 解析文件并写入clickhouse
            long start = System.currentTimeMillis();
            if (StrUtil.isNotBlank(dto.getTableName())) {
                log.info("新增File数据源：写数据库 START");
                String clusterTableName = dto.getTableName();
                String localTableName = DSUtil.getLocalTableName(dto.getTableName());
                fileDataSource.setLocalTableName(localTableName);
                fileDataSource.setClusterTableName(clusterTableName);
                if ("csv".equals(type)) {
                    DSUtil.writeCSV2Database(clickhouseDAO, dto.getFilePart(), clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
                } else if ("xlsx".equals(type)) {
                    DSUtil.writeXLSX2Database(clickhouseDAO, dto.getFilePart(), clickhouseCluster, databaseName, localTableName, clusterTableName, insertBatchSize);
                }
                log.info("新增File数据源：写数据库 FINISH, 耗时 {}", System.currentTimeMillis() - start);
            }

            // 上传数据源文件
            // 封装文件路径：用户ID/功能目录/数据源类型/文件名
            fileUploadPath = String.format("%d/%s/%s/%d.%s", userId, FunctionalCatalogEnum.datasource.name(), DataSourceTypeEnum.FILE.name(), id, type);
            start = System.currentTimeMillis();
            log.info("新增File数据源：上传文件 START");
            uploadFile(bucketName, fileUploadPath, filePart);
            log.info("新增File数据源：上传文件 FINISH, 耗时 {}", System.currentTimeMillis() - start);
            fileDataSource.setFilePath(fileUploadPath);

            // 保存数据源信息
            DataSource dataSource = new DataSource();
            BeanUtils.copyProperties(dto, dataSource, "id", "filePart");
            dataSource.setType(DataSourceTypeEnum.FILE);
            dataSource.setId(id);
            dataSource.setSubType(type);
            dataSource.setConfig(JSONObject.toJSONString(fileDataSource));
            save(dataSource);

            return trans(dataSource, fileDataSource);
        } catch (Exception e) {
            if (StrUtil.isNotBlank(fileUploadPath)) {
                myMinioClient.removeFile(bucketName, fileUploadPath);
            }
            if (StrUtil.isNotBlank(dto.getTableName())) {
                clickhouseDAO.dropTable(dto.getTableName(), clickhouseCluster);
                clickhouseDAO.dropTable(DSUtil.getLocalTableName(dto.getTableName()), clickhouseCluster);
            }
            log.error("新增File数据源异常", e);
            throw new RuntimeException("新增File数据源异常");
        }
    }

    @Override
    public DataSourceVO<FileDataSource> addFileDataSource2(FileDataSourceDTO dto) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("check");
        MultipartFile filePart = dto.getFilePart();
        // 验证文件格式：支持7z、rar、zip、csv
        String originalFilename = filePart.getOriginalFilename();
        String ext = FileUtil.extName(originalFilename);
        try {
            if ("CSV".equalsIgnoreCase(ext)){
                Charset charset = CharsetDetector.detect(filePart.getInputStream());
                if (Objects.isNull(charset)){
                    throw new BusinessException("无法识别文件编码");
                }
            }
        }catch (IOException e){
            log.error(e.getMessage(), e);
        }

        if (StrUtil.isNotBlank(dto.getTableName())) {
            if (StrUtil.isNotBlank(ext) && SUPPORT_FILE_TYPE.contains(ext.toUpperCase())) {
                if ("CSV".equalsIgnoreCase(ext) && filePart.getSize() > singleCSVLimit) {
                    throw new BusinessException("新增File数据源：单个CSV文件不能超过 " + ext);
                }
            } else {
                throw new BusinessException("新增File数据源：不支持的文件类型 " + ext);
            }
            if (!ConstUtil.TABLE_PATTERN.matcher(dto.getTableName()).matches()) {
                throw new BusinessException("新增File数据源：表名称不能以数字开头，并且只能包含字母数字下划线");
            }
            if (clickhouseDAO.checkIfExistsTable(dto.getTableName()) == 1) {
                throw new BusinessException("新增File数据源：写数据库表已经存在");
            }
        }
        stopWatch.stop();
        log.info("新增File数据源，校验数据完成，耗时：{} ms", stopWatch.getLastTaskTimeMillis());

        stopWatch.start("upload");
        long id = IdWorker.getId();
        File localFile;
        try {
            localFile = upload2LocalPath(filePart, originalFilename, id);
        } catch (IOException e) {
            throw new RuntimeException("新增File数据源: 本地写入失败", e);
        } finally {
            stopWatch.stop();
            log.info("新增File数据源，暂存文件完成，耗时：{} ms", stopWatch.getLastTaskTimeMillis());
        }

        // 保存数据源信息
        DataSource dataSource = new DataSource();
        BeanUtils.copyProperties(dto, dataSource, "id", "filePart");
        dataSource.setType(DataSourceTypeEnum.FILE);
        dataSource.setId(id);
        dataSource.setSubType(ext);
        dataSource.setLinkState(0);
        if (StrUtil.isNotBlank(dto.getTableName())) {
            dataSource.setUseState(0);
            dataSource.setRemark("处理中");
        } else {
            dataSource.setUseState(GlobalConstants.STATUS_1);
        }

        FileDataSource fileDataSource = new FileDataSource();
        fileDataSource.setClusterTableName(dto.getTableName());
        fileDataSource.setPathPrefix(AuthUtil.getTenantId().toString());
        fileDataSource.setFilePath(String.format("%d/%s/%s/%d.%s", AuthUtil.getUserId(), FunctionalCatalogEnum.datasource.name(), DataSourceTypeEnum.FILE.name(), id, ext));
        fileDataSource.setLocalPath(localFile.getAbsolutePath());
        fileDataSource.setRemark(dto.getRemark());
        dataSource.setConfig(JSONObject.toJSONString(fileDataSource));

        save(dataSource);

        // 设备文件数据源配置
        if (StrUtil.isNotBlank(dto.getTableName())) {
            fileDataSource.setWriteState(0);
            dataSource.setConfig(JSONObject.toJSONString(fileDataSource));
            updateById(dataSource);
            ThreadPoolUtil.DEFAULT_EXECUTOR.execute(new WriteDBTask(dataSource));
        } else {
            ThreadPoolUtil.DEFAULT_EXECUTOR.execute(new SyncFileTask(dataSource, fileDataSource));
        }

        return trans(dataSource, fileDataSource);
    }


    @Override
    @DSTransactional
    public DataSourceVO<FileDataSource> deleteFileDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("删除File数据源：数据源不存在");
        }

        if (Objects.nonNull(dataSource.getUseState()) && OpenedEnum.isOpened(dataSource.getUseState())) {
            throw new BusinessException("文件启用中，无法删除！！！");
        }

        // 删除权限表关联信息
        DSUtil.removeDSAuthorization(id);

        log.info("删除File数据源：{}", JSONObject.toJSONString(dataSource));
        removeById(id);

        FileDataSource fileDataSource = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);

        // 删除clickhouse表
        if (StrUtil.isNotBlank(fileDataSource.getLocalTableName())) {
            clickhouseDAO.dropTable(fileDataSource.getLocalTableName(), clickhouseCluster);
            clickhouseDAO.dropTable(fileDataSource.getClusterTableName(), clickhouseCluster);
        }

        // 删除上传的文件
        //myMinioClient.removeFile(fileDataSource.getPathPrefix(), fileDataSource.getFilePath());

        //取消测点关联
        meteService.cancelAssociate(id);
        return trans(dataSource, fileDataSource);
    }

    @Override
    public DataSourceVO<FileDataSource> updateFileDataSource(DataSourceDTO<?> dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("修改File数据源：修改File数据源不存在");
        }

        String oldDataSource = JSONObject.toJSONString(dataSource);
        dataSource.setName(dto.getName());
        dataSource.setRemark(dto.getRemark());
        dataSource.setUseState(dto.getUseState());
        String newDataSource = JSONObject.toJSONString(dataSource);
        log.info("修改File数据源：{} --> {}", oldDataSource, newDataSource);

        updateById(dataSource);
        return trans(dataSource);
    }

    @Override
    public DataSourceVO<FileDataSource> getFileDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("查看File数据源不存在");
        }
        DataSourceVO<FileDataSource> vo = trans(dataSource);
        FileDataSource detail = vo.getConfig();
        if (Objects.equals(detail.getSyncState(), 1)) {
            String objectName = null;
            try {
                objectName = URLDecoder.decode(detail.getFilePath(), StandardCharsets.UTF_8.name());
            } catch (UnsupportedEncodingException e) {
                throw new BusinessException("写入失败, " + e.getMessage());
            }
            String presignedObjectUrl = myMinioClient.getPresignedObjectUrl(minioProperties.getBucket(), objectName);
            detail.setTempUrl(presignedObjectUrl);
        }
        return vo;
    }


    @Override
    public List<DataSource> listFileDataSource(DataSourceQueryDTO dto) {
        return list(new LambdaQueryWrapper<DataSource>()
                .select(DataSource::getId, DataSource::getName, DataSource::getLinkState, DataSource::getUseState, DataSource::getRemark, DataSource::getCreateBy, DataSource::getCreateTime)
                .eq(DataSource::getType, DataSourceTypeEnum.FILE)
                .eq(dto.getUseState() != null, DataSource::getUseState, dto.getUseState())
                .eq(StrUtil.isNotBlank(dto.getCreateBy()), DataSource::getCreateBy, dto.getCreateBy())
                .like(StrUtil.isNotBlank(dto.getName()), DataSource::getName, dto.getName()));
    }

    @Override
    public Set<String> listFileType() {
        List<String> list = listObjs(new QueryWrapper<DataSource>()
                .select("DISTINCT `sub_type`").lambda()
                .eq(DataSource::getType, DataSourceTypeEnum.FILE.name()), o -> (String) o);
        LambdaQueryWrapper<DataSource> queryWrapper = new QueryWrapper<DataSource>().lambda().eq(DataSource::getType, DataSourceTypeEnum.DIR.name());
        List<DataSource> dirDatasourceList = this.list(queryWrapper);
        dirDatasourceList.forEach(item -> {
            DirDataSource dirDataSource = JSONObject.parseObject(item.getConfig(), DirDataSource.class);
            List<String> fileTypes = dirDataSource.getFileTypes();
            if (ObjectUtil.isNotEmpty(fileTypes)) {
                list.addAll(fileTypes);
            }
        });
        return new HashSet<>(list);
    }

    private DataSourceVO<FileDataSource> trans(DataSource dataSource) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        return trans(dataSource, config);
    }

    private DataSourceVO<FileDataSource> trans(DataSource dataSource, FileDataSource fileDataSource) {
        DataSourceVO<FileDataSource> dsVO = new DataSourceVO<>();
        BeanUtils.copyProperties(dataSource, dsVO);
        dsVO.setId(dataSource.getId());
        dsVO.setConfig(fileDataSource);
        return dsVO;
    }

    private void uploadFile(String bucketName, String fileUploadPath, MultipartFile filePart) {
        try (InputStream is = filePart.getInputStream()) {
            myMinioClient.uploadFile(bucketName, fileUploadPath, is);
        } catch (Exception e) {
            throw new RuntimeException("File数据源上传异常", e);
        }
    }

    private File upload2LocalPath(MultipartFile filePart, String fileName, long id) throws IOException {
        Path path = Paths.get(uploadLocalPath, id + "", fileName);
        if (!Files.exists(path)) {
            Files.createDirectories(path.getParent());
            Files.createFile(path);
        }
        File file = path.toFile();
        try (InputStream is = filePart.getInputStream(); FileOutputStream os = new FileOutputStream(file); FileChannel channel = os.getChannel()) {
            ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024 * 10);
            int readCount;
            while ((readCount = is.read(buffer.array())) != -1) {
                buffer.limit(readCount);
                channel.write(buffer);
                buffer.clear();
            }
        }
        return file;
    }

    class WriteDBTask implements Runnable {

        private final DataSource dataSource;
        private final FileDataSource config;

        public WriteDBTask(DataSource dataSource) {
            this.dataSource = dataSource;
            this.config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
            config.setLocalTableName(DSUtil.getLocalTableName(config.getClusterTableName()));
        }

        @Override
        public void run() {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            File dir = null;
            String bucket = config.getPathPrefix();
            String objectName = config.getFilePath();
            String ext = FileUtil.extName(objectName);
            String tempPath = System.getProperty("user.dir") + File.separator + "files" + File.separator + IdUtil.fastSimpleUUID();
            Path outPath = Paths.get(tempPath, "temfile." + ext);
            try(InputStream inputstream = myMinioClient.getInputstream(bucket, objectName)){
                // 创建新文件
                Files.createDirectories(outPath.getParent());
                Files.copy(inputstream, outPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                e.printStackTrace();
            }
            File tempFile = new File(outPath.toUri());
            try {
                if (!"csv".equalsIgnoreCase(ext)) {
                    String parent = FileUtil.getParent(tempPath, 2);
                    Path extracts = Files.createDirectories(Paths.get(parent, "extracts"));
                    String target = extracts.toString();
                    LocalCommand.extractFile(tempPath, target);
                    dir = extracts.toFile();
                    File[] files = dir.listFiles();
                    if (files == null || files.length == 0) {
                        throw new RuntimeException("新增File数据源: 解压文件异常: " + dataSource.getId());
                    }
                    tempFile = files[0];
                    ext = FileUtil.extName(tempFile);
                    if (!"csv".equalsIgnoreCase(ext)) {
                        throw new RuntimeException("新增File数据源: 压缩文件中文件格式异常：" + ext);
                    }
                }
                DSUtil.writeCSV2Database(clickhouseDAO, tempFile, clickhouseCluster, databaseName, config.getLocalTableName(), config.getClusterTableName(), insertBatchSize);
                config.setWriteState(1);
                config.setSyncState(0);
                dataSource.setRemark("同步中");
                dataSource.setConfig(JSONObject.toJSONString(config));
                updateById(dataSource);
                ThreadPoolUtil.DEFAULT_EXECUTOR.execute(new SyncFileTask(dataSource, config));
            } catch (Exception e) {
                clickhouseDAO.dropTable(config.getClusterTableName(), clickhouseCluster);
                clickhouseDAO.dropTable(config.getLocalTableName(), clickhouseCluster);
                dataSource.setRemark("写数据库失败");
                dataSource.setConfig(JSONObject.toJSONString(config));
                updateById(dataSource);
                throw new RuntimeException("新增File数据源" + dataSource.getId() + "，写数据库失败", e);
            } finally {
                if (dir != null) {
                    if (!FileUtil.del(dir)) {
                        log.error("新增File数据源{}，删除解压文件目录失败：{}", dataSource.getId(), dir.getAbsolutePath());
                    }
                }
                if(tempFile != null){
                    tempFile.delete();
                }
                stopWatch.stop();
                log.info("新增File数据源{}，写数据库完成，耗时：{} ms", dataSource.getId(), stopWatch.getLastTaskTimeMillis());
            }
        }
    }

    class SyncFileTask implements Runnable {
        private final DataSource dataSource;
        private final FileDataSource config;

        public SyncFileTask(DataSource dataSource, FileDataSource config) {
            this.dataSource = dataSource;
            this.config = config;
        }

        @Override
        public void run() {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            String bucket = config.getPathPrefix();
            String objectName = config.getFilePath();
            try (InputStream is = myMinioClient.getInputstream(bucket, objectName)) {
                myMinioClient.uploadFile(config.getPathPrefix(), config.getFilePath(), is);
                config.setSyncState(1);
                dataSource.setUseState(1);
                dataSource.setRemark(config.getRemark());
                dataSource.setConfig(JSONObject.toJSONString(config));
                updateById(dataSource);
            } catch (Exception e) {
                dataSource.setRemark("同步文件失败");
                dataSource.setConfig(JSONObject.toJSONString(config));
                updateById(dataSource);
                throw new RuntimeException("新增File数据源" + dataSource.getId() + "，同步文件失败", e);
            } finally {
                stopWatch.stop();
                log.info("新增File数据源{}，同步文件完成，耗时：{} ms", dataSource.getId(), stopWatch.getLastTaskTimeMillis());
            }
        }
    }

}
