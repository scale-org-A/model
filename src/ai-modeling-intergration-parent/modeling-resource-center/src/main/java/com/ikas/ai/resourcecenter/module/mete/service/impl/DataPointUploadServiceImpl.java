package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ikas.ai.common.command.CommandResult;
import com.ikas.ai.common.command.CommandServer;
import com.ikas.ai.common.command.CommandUtil;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DefaultSortEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.RunningStatusEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointUploadDao;
import com.ikas.ai.resourcecenter.module.mete.dao.DataPointUploadFileDao;
import com.ikas.ai.resourcecenter.module.mete.enums.UploadFileStateEnum;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointImportFile;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUpload;
import com.ikas.ai.resourcecenter.module.mete.model.DataPointUploadFile;
import com.ikas.ai.resourcecenter.module.mete.model.dto.*;
import com.ikas.ai.resourcecenter.module.mete.model.vo.*;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointImportFileService;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointUploadFileService;
import com.ikas.ai.resourcecenter.module.mete.service.DataPointUploadService;
import com.ikas.ai.resourcecenter.utils.JacksonUtil;
import com.ikas.ai.utils.AuthUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/10/20 14:57
 * @version: V1.0
 */
@Service
public class DataPointUploadServiceImpl extends ServiceImpl<DataPointUploadDao, DataPointUpload> implements DataPointUploadService {
    private static final Logger logger = LoggerFactory.getLogger(DataPointUploadServiceImpl.class);
    private static final int AVAILABLE_PROCESSORS = Runtime.getRuntime().availableProcessors();
    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = new ThreadPoolExecutor(AVAILABLE_PROCESSORS, AVAILABLE_PROCESSORS * 2, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), new DefaultThreadFactory());
    private static final Set<String> UPLOAD_FILE_TYPE = CollUtil.newHashSet("CSV", "ZIP", "7Z");
    private static final Pattern IP_PATTERN = Pattern.compile("(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})");
    private static final Pattern IP_DB_PATTERN = Pattern.compile("//(.*?):\\d+/([^\\?]*)");
    private static final String INTERRUPT_PREFIX = "datapoint:interrupt:";
    private static String uploadPath;
    private static String transportPath;
    private static String importPath;
    private static boolean pwdFreeSupport;
    private static String privateKey;

    private final DataSourceService dataSourceService;
    //    private final JDBCSupportHandler jdbcSupportHandler;
    private final DataPointUploadFileDao uploadFileDAO;
    private final DataPointImportFileService importFileService;
    private final DataPointUploadFileService uploadFileService;
    private final RedisTemplate<String, Object> redisTemplate;

    public DataPointUploadServiceImpl(
            DataSourceService dataSourceService,
//            JDBCSupportHandler jdbcSupportHandler,
            DataPointUploadFileDao uploadFileDAO,
            DataPointImportFileService importFileService,
            DataPointUploadFileService uploadFileService,
            RedisTemplate<String, Object> redisTemplate,
            @Value("${data.point.upload.path:/opt/upload/datapoint}") String uploadPath,
            @Value("${data.point.transport.path:/data/tdengine_data_upload}") String transportPath,
            @Value("${data.point.import.path:/upload}") String importPath,
            @Value("${data.point.syncfile.pwdfree.support:false}") boolean pwdFreeSupport,
            @Value("${rsa.private.key}") String privateKey
    ) {
        this.dataSourceService = dataSourceService;
//        this.jdbcSupportHandler = jdbcSupportHandler;
        this.uploadFileDAO = uploadFileDAO;
        this.importFileService = importFileService;
        this.uploadFileService = uploadFileService;
        this.redisTemplate = redisTemplate;
        DataPointUploadServiceImpl.uploadPath = uploadPath;
        DataPointUploadServiceImpl.transportPath = transportPath;
        DataPointUploadServiceImpl.importPath = importPath;
        DataPointUploadServiceImpl.pwdFreeSupport = pwdFreeSupport;
        DataPointUploadServiceImpl.privateKey = privateKey;
    }

    @Override
    public DataPointUpload addUploadInfo(DataPointUploadDTO dto) {
        DataPointUpload po = new DataPointUpload();
        BeanUtils.copyProperties(dto, po);
        po.setState(GlobalConstants.STATUS_1);
        save(po);
        return po;
    }

    @Override
    public DataPointUpload deleteUploadInfo(Long id) {
        DataPointUpload po = getById(id);
        Assert.notNull(po, "测点数据不存在: {}", id);
        po.setState(GlobalConstants.STATUS_2);
        updateById(po);
        return po;
    }

    @Override
    public DataPointUpload updateUploadInfo(DataPointUploadDTO dto) {
        DataPointUpload po = getById(dto.getId());
        Assert.notNull(po, "测点数据不存在: {}", dto.getId());
        BeanUtils.copyProperties(dto, po);
        updateById(po);
        return po;
    }

    @Override
    public Map<String, Integer> checkIfExistFile(DataPointCheckFileDTO dto) {
        List<String> md5s = dto.getMd5s();
        Map<String, Integer> data = new HashMap<>(md5s.size());
        md5s.forEach(md5 -> data.put(md5, 0));
        uploadFileDAO.selectList(new LambdaQueryWrapper<DataPointUploadFile>()
                        .select(DataPointUploadFile::getFileMd5, DataPointUploadFile::getFilePath)
                        .in(DataPointUploadFile::getFileMd5, md5s)
                        .eq(DataPointUploadFile::getUploadState, UploadFileStateEnum.SUCCESS.getCode())
                        .eq(DataPointUploadFile::getState, GlobalConstants.STATUS_1)
                        .groupBy(DataPointUploadFile::getFileMd5))
                .forEach(i -> {
                    if (Files.exists(Paths.get(i.getFilePath()))) {
                        data.put(i.getFileMd5(), 1);
                    }
                });
        return data;
    }

    @Override
    public DataPointUploadFile addUploadFileInfo(DataPointFileInfoDTO dto) {
        String ext = FileUtil.extName(dto.getFileName());
        if (StrUtil.isBlank(ext) || !UPLOAD_FILE_TYPE.contains(ext.toUpperCase())) {
            throw new RuntimeException("仅支持上传CSV、ZIP、RAR、7Z格式，且解压后为CSV的文件");
        }
        DataPointUpload po = getById(dto.getUploadId());
        if (po == null || !Objects.equals(po.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("测点数据导入：导入记录不存在");
        }
        long id = IdWorker.getId();
        Path filePath = Paths.get(uploadPath, id + "", dto.getFileName());
        if (Files.exists(filePath)) {
            throw new RuntimeException("测点数据导入：请勿重复上传同名文件");
        }
        DataPointUploadFile uploadFile = new DataPointUploadFile();
        uploadFile.setId(id);
        uploadFile.setUploadId(po.getId());
        uploadFile.setFileName(dto.getFileName());
        uploadFile.setFileMd5(dto.getFileMd5());
        uploadFile.setFileSize(dto.getFileSize());
        uploadFile.setFilePath(filePath.toString());
        uploadFile.setFileType(ext);
        uploadFile.setUploadSize(0L);
        uploadFile.setSyncState(0);
        uploadFile.setState(GlobalConstants.STATUS_1);
        uploadFileDAO.insert(uploadFile);
        return uploadFile;
    }

    @Override
    @Transactional
    public DataPointUploadFile uploadFile(DataPointUploadFileDTO dto) {
        DataPointUploadFile uploadFile = uploadFileDAO.selectById(dto.getUploadFileId());
        if (uploadFile == null || !Objects.equals(uploadFile.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("文件上传记录不存在");
        }

        DataPointUpload uploadInfo = getById(uploadFile.getUploadId());
        if (uploadInfo == null || !Objects.equals(uploadInfo.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("测点数据导入记录不存在");
        }

        MultipartFile multipartFile = dto.getFile();
        String ext = FileUtil.extName(multipartFile.getOriginalFilename());
        if (StrUtil.isBlank(ext) || !UPLOAD_FILE_TYPE.contains(ext.toUpperCase())) {
            logger.error("测点数据文件上传异常，文件格式不正确：{}", ext);
            throw new RuntimeException("仅支持上传CSV、ZIP、RAR、7Z格式，且解压后为CSV的文件");
        }

        boolean uploadFail = false;
        Path path = Paths.get(uploadFile.getFilePath());
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
            }
            try (InputStream is = multipartFile.getInputStream(); FileOutputStream os = new FileOutputStream(uploadFile.getFilePath()); FileChannel channel = os.getChannel()) {
                ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024 * 20);
                int readCount;
                while ((readCount = is.read(buffer.array())) != -1) {
                    buffer.limit(readCount);
                    channel.write(buffer);
                    buffer.clear();
                }
            }
            uploadFile.setUploadSize(multipartFile.getSize());
            uploadFile.setUploadState(UploadFileStateEnum.SUCCESS.getCode());
            uploadFileService.updateById(uploadFile);
        } catch (Exception e) {
            uploadFail = true;
            logger.error("测点数据上传文件异常", e);
            // 异常文件状态
            uploadFile.setUploadState(UploadFileStateEnum.FAIL.getCode());
            uploadFileService.updateById(uploadFile);
        }
        if (!uploadFail) {
            afterUploadSucceed(dto, uploadInfo, uploadFile);
            logger.info("测点数据文件上传完成，md5: {}, name: {}", uploadFile.getFileMd5(), uploadFile.getFileName());
        } else {
            FileUtil.del(path.getParent());
            logger.info("测点数据文件上传失败，md5: {}, name: {}", uploadFile.getFileMd5(), uploadFile.getFileName());
        }
        return uploadFile;
    }

    @Override
    public void updateUploadProgress(DataPointUploadProgressDTO dto) {
        uploadFileDAO.update(null, new LambdaUpdateWrapper<DataPointUploadFile>()
                .set(DataPointUploadFile::getUploadState, UploadFileStateEnum.UPLOADING.getCode())
                .set(DataPointUploadFile::getUploadSize, dto.getProgress())
                .eq(DataPointUploadFile::getId, dto.getId())
                .and(l -> l.eq(DataPointUploadFile::getUploadState, UploadFileStateEnum.UPLOADING.getCode()).or().isNull(DataPointUploadFile::getUploadState)));
    }

    @Override
    public DataPointUploadFile interruptFileUpload(Long id) {
        DataPointUploadFile uploadFile = uploadFileDAO.selectById(id);
        if (uploadFile == null || !Objects.equals(uploadFile.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("文件上传记录不存在");
        }
        if (Objects.isNull(uploadFile.getUploadState()) || Objects.equals(uploadFile.getUploadState(), UploadFileStateEnum.UPLOADING.getCode())) {
            uploadFile.setUploadState(UploadFileStateEnum.CANCEL.getCode());
            uploadFileService.updateById(uploadFile);
            Path path = Paths.get(uploadFile.getFilePath());
            FileUtil.del(path.getParent());
        } else {
            throw new RuntimeException("文件已经上传完成，不能取消");
        }
        return uploadFile;
    }

    private void afterUploadSucceed(DataPointUploadFileDTO dto, DataPointUpload uploadInfo, DataPointUploadFile uploadFile) {
        List<DataPointImportFile> importFiles;
        try {
            importFiles = listExtractFiles(uploadFile);
        } catch (IOException e) {
            throw new RuntimeException("测点数据文件, 获取导入文件列表异常", e);
        }

        if (dto.getImportId() != null) {
            importFileService.update(new LambdaUpdateWrapper<DataPointImportFile>()
                    .set(DataPointImportFile::getState, GlobalConstants.STATUS_2)
                    .eq(DataPointImportFile::getId, dto.getImportId()));
        }
        // 执行处理
        if (dto.getProcess() == 1) {
            DEFAULT_EXECUTOR.submit(new ProcessTask(uploadInfo, uploadFile, importFiles));
        }
    }

    @Override
    public DataPointUploadFile deleteUploadFile(Long id) {
        DataPointUploadFile po = uploadFileService.getById(id);
        Assert.notNull(po, "测点数据导入记录不存在: {}", id);
        po.setState(GlobalConstants.STATUS_2);
        uploadFileService.updateById(po);
        Path path = Paths.get(po.getFilePath());
        if (Files.exists(path)) {
            FileUtil.del(path.getParent());
        }
        return po;
    }

    @Override
    public DataPointUploadInfoVO getUploadInfo(Long id) {
        DataPointUpload po = getById(id);
        if (po == null || po.getState() != GlobalConstants.STATUS_1) {
            throw new RuntimeException("测点数据导入记录不存在：" + id);
        }
        List<DataPointUploadFile> files = uploadFileService.list(new LambdaQueryWrapper<DataPointUploadFile>()
                .eq(DataPointUploadFile::getUploadId, id)
                .eq(DataPointUploadFile::getState, GlobalConstants.STATUS_1));

        boolean uploading = false;
        boolean uploadFail = false;
        boolean processing = false;
        boolean processFail = false;
        for (DataPointUploadFile file : files) {
            if (!uploading && Objects.equals(file.getUploadState(), UploadFileStateEnum.UPLOADING.getCode())) {
                uploading = true;
            }
            if (!uploadFail && Objects.equals(file.getUploadState(), UploadFileStateEnum.FAIL.getCode())) {
                uploadFail = true;
            }
            if (!processing && Objects.equals(file.getProcessState(), UploadFileStateEnum.PROCESSING.getCode())) {
                processing = true;
            }
            if (!processFail && Objects.equals(file.getProcessState(), UploadFileStateEnum.FAIL.getCode())) {
                processFail = true;
            }
        }

        if (uploadFail) {
            po.setUploadState(UploadFileStateEnum.FAIL.getCode());
        } else if (uploading) {
            po.setUploadState(UploadFileStateEnum.UPLOADING.getCode());
        } else {
            po.setUploadState(UploadFileStateEnum.SUCCESS.getCode());
        }

        if (processFail) {
            po.setProcessState(UploadFileStateEnum.FAIL.getCode());
        } else if (processing) {
            po.setProcessState(UploadFileStateEnum.PROCESSING.getCode());
        } else {
            po.setProcessState(UploadFileStateEnum.SUCCESS.getCode());
        }

        return new DataPointUploadInfoVO(po, files);
    }

    @Override
    public List<DataPointUploadVO> listUploadInfo(DataPointUploadQueryDTO dto) {
        PageHelper.startPage(dto.getPage(), dto.getSize(), StrUtil.isNotBlank(dto.getOrderBy()) ? dto.getOrderBy() : DefaultSortEnum.CREATE_TIME_DESC.sort);
        Page page = (Page) list(new LambdaQueryWrapper<DataPointUpload>()
                .like(StrUtil.isNotBlank(dto.getName()), DataPointUpload::getName, dto.getName())
                .eq(DataPointUpload::getState, GlobalConstants.STATUS_1)
                .eq(DataPointUpload::getCreateBy, AuthUtil.getUsername())
                .eq(DataPointUpload::getTenantId, AuthUtil.getTenantId()));
        if (CollUtil.isEmpty(page)) return page;
        int size = page.size();
        Map<Long, DataPointUploadVO> map = new HashMap<>(size);
        Page<DataPointUploadVO> vos = new Page<>(page.getPageNum(), page.getPageSize());
        vos.setTotal(page.getTotal());
        List<Long> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            DataPointUpload po = (DataPointUpload) page.get(i);
            ids.add(po.getId());
            DataPointUploadVO vo = new DataPointUploadVO();
            BeanUtils.copyProperties(po, vo);
            map.put(po.getId(), vo);
            vos.add(vo);
        }
        // 统计上传进度
        Map<Long, List<DataPointUploadFile>> collect = uploadFileService.list(new LambdaQueryWrapper<DataPointUploadFile>()
                        .select(DataPointUploadFile::getUploadId, DataPointUploadFile::getFileSize, DataPointUploadFile::getUploadSize, DataPointUploadFile::getUploadState)
                        .in(DataPointUploadFile::getUploadId, ids).eq(DataPointUploadFile::getState, GlobalConstants.STATUS_1))
                .stream().collect(Collectors.groupingBy(DataPointUploadFile::getUploadId, Collectors.toList()));
        collect.forEach((k, v) -> {
            DataPointUploadVO vo = map.get(k);
            Map<Integer, Long> stateCounts = v.stream().collect(Collectors.groupingBy(i -> {
                Integer uploadState = i.getUploadState();
                return uploadState == null ? -1 : uploadState;
            }, Collectors.counting()));
//            v.forEach(i -> {
//                vo.addFileSize(i.getFileSize());
//                if (!Objects.equals(i.getUploadState(), UploadFileStateEnum.FAIL.getCode())) {
//                    vo.addUploadSize(i.getUploadSize());
//                }
//            });
//            vo.setUploadProgress((int) (vo.getUploadSize() * 100 / vo.getFileSize()));
            long successCount = stateCounts.getOrDefault(UploadFileStateEnum.SUCCESS.getCode(), 0L);
            vo.setUploadProgress((int) (successCount * 100 / v.size()));
            long processCount = stateCounts.getOrDefault(UploadFileStateEnum.PROCESSING.getCode(), 0L);
            if (processCount > 0) {
                vo.setUploadState(UploadFileStateEnum.PROCESSING.getCode());
            } else if (successCount > 0) {
                vo.setUploadState(UploadFileStateEnum.SUCCESS.getCode());
            } else if (stateCounts.getOrDefault(UploadFileStateEnum.FAIL.getCode(), 0L) > 0) {
                vo.setUploadState(UploadFileStateEnum.FAIL.getCode());
            }
        });
        // 统计处理进度
        importFileService.listMaps(new QueryWrapper<DataPointImportFile>()
                        .select("`upload_id`", "COUNT(*) AS total",
                                "COUNT(CASE WHEN process_state = 1 THEN 1 ELSE NULL END) AS succeed",
                                "COUNT(CASE WHEN process_state = 0 THEN 1 ELSE NULL END) AS processing",
                                "COUNT(CASE WHEN process_state > 1 THEN 1 ELSE NULL END) AS failed")
                        .in("`upload_id`", ids)
                        .eq("`state`", GlobalConstants.STATUS_1)
                        .groupBy("`upload_id`"))
                .forEach(i -> {
                    Number num = (Number) i.get("upload_id");
                    DataPointUploadVO vo = map.get(num.longValue());
                    long total = ((Number) i.get("total")).longValue();
                    vo.setImportCount(total);
                    long succeed = ((Number) i.get("succeed")).longValue();
                    vo.setFinishImport(succeed);
                    if (total > 0) {
                        vo.setImportProgress((int) (succeed * 100 / total));
                        if (((Number) i.get("processing")).longValue() > 0) {
                            vo.setProcessState(UploadFileStateEnum.PROCESSING.getCode());
                        } else if (succeed > 0) {
                            vo.setProcessState(UploadFileStateEnum.SUCCESS.getCode());
                        } else if (((Number) i.get("failed")).longValue() > 0) {
                            vo.setProcessState(UploadFileStateEnum.FAIL.getCode());
                        }
                    } else {
                        vo.setImportProgress(0);
                    }
                });
        return vos;
    }

    @Override
    public void processFile(Long id) {
        DataPointUpload po = getById(id);
        if (po == null || !Objects.equals(po.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("测点数据导入记录不存在：" + id);
        }
        List<DataPointUploadFile> uploadFiles = uploadFileDAO.selectList(new LambdaQueryWrapper<DataPointUploadFile>()
                .eq(DataPointUploadFile::getUploadId, id)
                .eq(DataPointUploadFile::getUploadState, UploadFileStateEnum.SUCCESS.getCode())
                .isNull(DataPointUploadFile::getProcessState));
        if (CollUtil.isNotEmpty(uploadFiles)) {
            redisTemplate.delete(INTERRUPT_PREFIX + id);
            Map<Long, List<DataPointImportFile>> map = importFileService.list(new LambdaQueryWrapper<DataPointImportFile>()
                            .eq(DataPointImportFile::getUploadId, id)
                            .eq(DataPointImportFile::getState, GlobalConstants.STATUS_1)
                            .isNull(DataPointImportFile::getProcessState))
                    .stream().collect(Collectors.groupingBy(DataPointImportFile::getUploadFileId, Collectors.toList()));
            uploadFiles.forEach(uploadFile -> DEFAULT_EXECUTOR.submit(new ProcessTask(po, uploadFile, map.get(uploadFile.getId()))));
        }
    }

    @Override
    public void interruptProcess(Long id) {
        DataPointUpload po = getById(id);
        if (po == null || !Objects.equals(po.getState(), GlobalConstants.STATUS_1)) {
            throw new RuntimeException("测点数据导入记录不存在：" + id);
        }
        update(new LambdaUpdateWrapper<DataPointUpload>()
                .set(DataPointUpload::getProcessState, UploadFileStateEnum.CANCEL.getCode())
                .eq(DataPointUpload::getId, id));
        redisTemplate.opsForValue().set(INTERRUPT_PREFIX + id, id, 1440, TimeUnit.MINUTES);
        CommandUtil.interrupt(id);
    }

    @Override
    public DiskSpaceInfoVO getDiskSpaceInfo(RemoteServerDTO dto) {
        try {
            String command = "df " + transportPath + " | grep '^/dev'";
            CommandResult result = CommandUtil.execRemoteCommand(dto.getHost(), dto.getPort(), dto.getUsername(), RSAUtils.decode(dto.getPassword(), privateKey), command);
            if (result.ok()) {
                String[] arr = result.getResult().split("\\s+");
                if (arr.length != 6) {
                    logger.error("获取磁盘信息失败,返回结果异常：{}, {}", result.getResult(), JacksonUtil.writeValueAsString(dto));
                    throw new RuntimeException("获取磁盘信息失败，查询磁盘命令异常");
                }
                DiskSpaceInfoVO vo = new DiskSpaceInfoVO();
                vo.setFilesystem(arr[0]);
                vo.setSize(arr[1]);
                vo.setUsed(arr[2]);
                vo.setAvailable(arr[3]);
                vo.setUsageRate(arr[4]);
                vo.setMountedOn(arr[5]);
                return vo;
            }
            logger.error("获取磁盘信息异常：{}, {}", result.getError(), JacksonUtil.writeValueAsString(dto));
            throw new RuntimeException("获取磁盘信息失败，连接服务器异常");
        } catch (IOException e) {
            logger.error("获取磁盘信息异常：" + JacksonUtil.writeValueAsString(dto), e);
            throw new RuntimeException("获取磁盘信息失败，连接服务器异常");
        }
    }

    @Override
    public List<DataPointDBNameVO> getTDEngineDBNames() {
        DataSourceQueryDTO dto = new DataSourceQueryDTO();
        dto.setType(DataSourceTypeEnum.JDBC);
        dto.setSubType(JdbcTypeEnum.TDEngine3.name());
        List<DataSource> dataSources = dataSourceService.listSpecificDataSourceByUser(dto);
        if (CollUtil.isNotEmpty(dataSources)) {
            return dataSources.stream().filter(ds -> Objects.equals(ds.getLinkState(), RunningStatusEnum.normal.code)).map(ds -> {
                DataPointDBNameVO vo = new DataPointDBNameVO();
                vo.setDatasourceId(ds.getId());
                vo.setDatasourceName(ds.getName());
                getIpAndDB(ds.getConfig(), vo);
                return vo;
            }).filter(vo -> CollUtil.isNotEmpty(vo.getDatabaseNames())).collect(Collectors.toList());
        }
//        if (CollUtil.isNotEmpty(dataSources)) {
//            return dataSources.stream().filter(ds -> ds.getLinkState() == RunningStatusEnum.normal.code).map(ds -> {
//                DataPointDBNameVO vo = new DataPointDBNameVO();
//                vo.setDatasourceId(ds.getId());
//                vo.setDatasourceName(ds.getName());
//                vo.setIp(getIpFromConfig(ds.getConfig()));
//                try (Connection connection = DSUtil.getConnection(ds)) {
//                    List<String> catalogs = jdbcSupportHandler.getCatalogs(ds, connection);
//                    vo.setDatabaseNames(catalogs);
//                } catch (Exception e) {
//                    logger.error("获取TDEngine数据库名称失败：{}", e.getMessage());
//                }
//                return vo;
//            }).collect(Collectors.toList());
//        }
        return Collections.emptyList();
    }

    @Override
    public Map<String, Integer> getUploadFileProgress(Long id) {
        Map<String, Integer> data = new HashMap<>();
        uploadFileDAO.selectList(new LambdaQueryWrapper<DataPointUploadFile>().eq(DataPointUploadFile::getUploadId, id))
                .forEach(i -> data.put(i.getFileMd5(), (int) (i.getUploadSize() * 100 / i.getFileSize())));
        return data;
    }

    @Override
    public List<DataPointUploadFile> getUploadFiles(Long id) {
        return uploadFileDAO.selectList(new LambdaQueryWrapper<DataPointUploadFile>()
                .eq(DataPointUploadFile::getUploadId, id)
                .eq(DataPointUploadFile::getState, GlobalConstants.STATUS_1));
    }

    @Override
    public List<DataPointImportFile> getImportFiles(DataPointImportQueryDTO dto) {
        return importFileService.list(new LambdaQueryWrapper<DataPointImportFile>()
                .eq(DataPointImportFile::getUploadId, dto.getUploadId())
                .eq(DataPointImportFile::getState, GlobalConstants.STATUS_1)
                .like(StrUtil.isNotBlank(dto.getName()), DataPointImportFile::getFileName, dto.getName())
                .eq(dto.getProcessState() != null, DataPointImportFile::getProcessState, dto.getProcessState()));
    }

    @Override
    public DataPointImportProgressVO getImportProgress(Long uploadId) {
        Map<String, Object> progress = importFileService.getMap(new QueryWrapper<DataPointImportFile>()
                .select("COUNT(*) AS total", "SUM(CASE WHEN process_state = 1 THEN 1 ELSE 0 END) AS succeed", "SUM(CASE WHEN process_state = 2 THEN 1 ELSE 0 END) AS failed")
                .eq("upload_id", uploadId)
                .eq("state", GlobalConstants.STATUS_1));
        DataPointImportProgressVO vo = new DataPointImportProgressVO();
        Number num = (Number) progress.get("total");
        vo.setTotal(num.longValue());
        if (vo.getTotal() > 0) {
            num = (Number) progress.get("succeed");
            vo.setSucceed(num.longValue());
            num = (Number) progress.get("failed");
            vo.setFailed(num.longValue());
        }
        return vo;
    }

    @Override
    public DataPointImportFile deleteImportFile(Long id) {
        DataPointImportFile importFile = importFileService.getById(id);
        Assert.notNull(importFile, "处理记录不存在：{}", id);
        DataPointUpload uploadInfo = getById(importFile.getUploadId());
        Assert.notNull(uploadInfo, "导入记录不存在：{}", id);
        ImportTask task = new ImportTask(uploadInfo, importFile);

        try {
            task.chooseCommand();
            task.dropTable();
        } catch (IOException e) {
            throw new RuntimeException("删除处理记录失败 " + id, e);
        }

        importFileService.update(new LambdaUpdateWrapper<DataPointImportFile>()
                .set(DataPointImportFile::getState, GlobalConstants.STATUS_2)
                .eq(DataPointImportFile::getId, id));
        importFile.setState(GlobalConstants.STATUS_2);
        return importFile;
    }

    private void getIpAndDB(String config, DataPointDBNameVO vo) {
        if (StrUtil.isNotBlank(config)) {
            JSONObject json = JSONObject.parseObject(config);
            String url = json.getString("url");
            if (StrUtil.isNotBlank(url)) {
                Matcher matcher = IP_DB_PATTERN.matcher(url);
                if (matcher.find()) {
                    vo.setIp(matcher.group(1));
                    vo.setDatabaseNames(Collections.singletonList(matcher.group(2)));
                }
            }
        }
    }

    private List<DataPointImportFile> listExtractFiles(DataPointUploadFile uploadFile) throws IOException {
        List<String> importFileNames = new ArrayList<>(32);
        String ext = uploadFile.getFileType();
        String listFilesInArchiveCMD = null;
        switch (ext.toUpperCase()) {
            case "7Z":
                listFilesInArchiveCMD = String.format("7za l %s | tail -n +21 | head -n -2 | awk '{print $NF}'", uploadFile.getFilePath());
                break;
            case "ZIP":
                listFilesInArchiveCMD = String.format("unzip -l %s | tail -n +4 | head -n -2 | awk '{print $NF}'", uploadFile.getFilePath());
                break;
            case "RAR":
                listFilesInArchiveCMD = String.format("unrar l %s | tail -n +10 | head -n -2 | awk '{if (NF == 1) print $1}'", uploadFile.getFilePath());
                break;
            case "CSV":
                importFileNames.add(uploadFile.getFileName());
                break;
            default:
                throw new RemoteException("不支持的文件类型，type: " + ext + ", uploadId: " + uploadFile.getUploadId() + ", fileId: " + uploadFile.getId());
        }
        if (StrUtil.isNotBlank(listFilesInArchiveCMD)) {
            logger.info("测点数据文件上传{}，获取处理文件：{}", uploadFile.getId(), listFilesInArchiveCMD);
            CommandResult result = CommandUtil.execLocalCommand(listFilesInArchiveCMD, importFileNames::add);
            if (CollUtil.isEmpty(importFileNames)) {
                logger.warn("测点数据文件上传{}，获取处理文件异常：{}", uploadFile.getId(), JacksonUtil.writeValueAsString(result));
            }
        }

        List<DataPointImportFile> importFiles = new ArrayList<>(importFileNames.size());
        for (String fileName : importFileNames) {
            DataPointImportFile importFile = new DataPointImportFile();
            importFile.setUploadId(uploadFile.getUploadId());
            importFile.setUploadFileId(uploadFile.getId());
            importFile.setFileName(fileName);
            String type = FileUtil.extName(fileName);
            importFile.setFileType(type);
            importFile.setState(GlobalConstants.STATUS_1);
            if (!"CSV".equalsIgnoreCase(type)) {
                importFile.setProcessState(UploadFileStateEnum.FAIL.getCode());
                importFile.setProcessDesc("文件格式不符合要求");
            }
            importFiles.add(importFile);
        }
        importFileService.saveBatch(importFiles);

        return importFiles;
    }

    private boolean isProcessInterrupted(Long uploadId) {
        String key = INTERRUPT_PREFIX + uploadId;
        Object o = redisTemplate.opsForValue().get(key);
        return Objects.nonNull(o);
    }

    private void checkIfInterrupted(Long uploadId) {
        if (isProcessInterrupted(uploadId)) {
            throw new ProcessInterrupt();
        }
    }

    class ProcessTask implements Runnable {
        private static final String SCP_COMMAND_TEMPLATE = "scp %s %s@%s:%s";
        private static final String SSHPASS_SCP_COMMAND_TEMPLATE = "sshpass -p '%s' scp -o StrictHostKeyChecking=no %s %s@%s:%s";
        private static final String EXTRACT_7Z_FILE_COMMAND_TEMPLATE = "7za x %s -o%s";
        private static final String EXTRACT_ZIP_FILE_COMMAND_TEMPLATE = "unzip -o -q %s -d %s";
        private static final String EXTRACT_RAR_FILE_COMMAND_TEMPLATE = "unrar -x %s %s";

        private final DataPointUpload uploadInfo;
        private final DataPointUploadFile uploadFile;
        private final List<DataPointImportFile> importFiles;
        private final String transportDir;
        private final String transportFilePath;
        private final String extractFileDir;
        private final CommandServer server;

        private long startTime;

        public ProcessTask(DataPointUpload uploadInfo, DataPointUploadFile uploadFile, List<DataPointImportFile> importFiles) {
            logger.info("测点数据文件处理{}, {} START", uploadInfo.getId(), uploadFile.getId());
            this.uploadInfo = uploadInfo;
            this.uploadFile = uploadFile;
            this.importFiles = CollUtil.isEmpty(importFiles) ? Collections.emptyList() : importFiles;
            Path path = Paths.get(transportPath, uploadFile.getId().toString());
            this.transportDir = path.toString();
            this.transportFilePath = path.resolve(uploadFile.getFileName()).toString();
            this.extractFileDir = path.resolve(uploadInfo.getId().toString()).toString();
            this.server = new CommandServer(uploadInfo.getHost(), uploadInfo.getPort(), uploadInfo.getUsername(), RSAUtils.decode(uploadInfo.getPassword(), privateKey));
            startTime = System.currentTimeMillis();
        }

        @Override
        public void run() {
            boolean success = false;
            try {
                startProcess();
                if (CollUtil.isEmpty(importFiles)) {
                    uploadFileService.update(new LambdaUpdateWrapper<DataPointUploadFile>()
                            .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.SUCCESS.getCode())
                            .eq(DataPointUploadFile::getId, uploadFile.getId()));
                    FileUtil.del(Paths.get(uploadPath, uploadInfo.getId().toString()));
                    logger.info("测点数据文件处理{}, {}，删除本地 【空】 文件：{}", uploadInfo.getId(), uploadFile.getId(), uploadFile.getFilePath());
                    return;
                }
                transportFile();
                extractFile();
                success = true;
            } catch (IgnoreProcess e) {
                logger.error("测点数据文件处理{}, {}，{}", uploadInfo.getId(), uploadFile.getId(), e.getMessage());
                return;
            } catch (SCPException e) {
                uploadFileService.processFailed(uploadFile, "系统异常");
                logger.error("测点数据文件处理{}, {}，同步文件失败：{}", uploadInfo.getId(), uploadFile.getId(), e.getMessage());
            } catch (ExtractException e) {
                uploadFileService.processFailed(uploadFile, "解压文件失败");
                logger.error("测点数据文件处理{}, {}，解压文件失败：{}", uploadInfo.getId(), uploadFile.getId(), e.getMessage());
            } catch (ProcessInterrupt e) {
                uploadFileService.processFailed(uploadFile, "已取消");
                logger.warn("测点数据文件处理{}, {}，用户中断处理", uploadInfo.getId(), uploadFile.getId());
            } catch (Exception e) {
                uploadFileService.processFailed(uploadFile, "系统异常");
                logger.error("测点数据文件处理" + uploadInfo.getId() + ", " + uploadFile.getId(), e);
            }

            // 文件导入流程
            if (success) {
                importFiles();
            } else {
                try {
                    deleteRemoteFile();
                } catch (IOException e) {
                    logger.error(String.format("测点数据文件处理%d, %d，删除远程文件异常", uploadFile.getUploadId(), uploadFile.getId()), e);
                }
            }
        }

        private void startProcess() {
            Path path = Paths.get(uploadFile.getFilePath());
            if (!Files.exists(path)) {
                uploadFileService.processFailed(uploadFile, "文件不存在");
                throw new IgnoreProcess("文件不存在");
            }
            boolean isOK = uploadFileService.startProcess(uploadFile);
            if (!isOK) {
                throw new IgnoreProcess("修改处理状态失败");
            }
        }

        private void transportFile() throws IOException {
            checkIfInterrupted(uploadInfo.getId());
            String mkdirCommand = "mkdir -p " + transportDir;
            logger.info("测点数据文件处理{}, {}，创建文件夹：{}", uploadInfo.getId(), uploadFile.getId(), mkdirCommand);
            CommandResult result = CommandUtil.execRemoteCommand(server, mkdirCommand);
            String errMsg = result.getError();
            if (StrUtil.isNotBlank(errMsg)) {
                throw new SCPException(errMsg);
            }
            String scpCommand;
            if (pwdFreeSupport) {
                scpCommand = String.format(SCP_COMMAND_TEMPLATE, uploadFile.getFilePath(), uploadInfo.getUsername(), uploadInfo.getHost(), transportDir);
            } else {
                scpCommand = String.format(SSHPASS_SCP_COMMAND_TEMPLATE, server.getPassword(), uploadFile.getFilePath(), uploadInfo.getUsername(), uploadInfo.getHost(), transportDir);
            }
            logger.info("测点数据文件处理{}, {}，同步文件：{}", uploadInfo.getId(), uploadFile.getId(), scpCommand);
            result = CommandUtil.execLocalCommand(scpCommand, uploadInfo.getId());
            errMsg = result.getError();
            if (StrUtil.isNotBlank(errMsg)) {
                logger.info("测点数据文件处理{}, {}，同步文件 errMsg：{}", uploadInfo.getId(), uploadFile.getId(), errMsg);
            }
//            if (StrUtil.isNotBlank(errMsg) && !errMsg.startsWith("Warning") && !errMsg.startsWith("Authorized users only")) {
//                throw new SCPException(errMsg);
//            }
        }

        private void extractFile() throws IOException {
            checkIfInterrupted(uploadInfo.getId());
            String command = "mkdir -p " + extractFileDir;
            logger.info("测点数据文件处理{}, {}，创建文件夹：{}", uploadInfo.getId(), uploadFile.getId(), command);
            CommandResult result = CommandUtil.execRemoteCommand(server, command);
            if (StrUtil.isNotBlank(result.getError())) {
                throw new ExtractException(result.getError());
            }

            String ext = uploadFile.getFileType();
            String extractCommand = null;
            switch (ext.toUpperCase()) {
                case "7Z":
                    extractCommand = String.format(EXTRACT_7Z_FILE_COMMAND_TEMPLATE, transportFilePath, extractFileDir);
                    break;
                case "ZIP":
                    extractCommand = String.format(EXTRACT_ZIP_FILE_COMMAND_TEMPLATE, transportFilePath, extractFileDir);
                    break;
                case "RAR":
                    extractCommand = String.format(EXTRACT_RAR_FILE_COMMAND_TEMPLATE, transportFilePath, extractFileDir);
                    break;
                case "CSV":
                    command = String.format("mv %s %s", transportFilePath, extractFileDir);
                    logger.info("测点数据文件处理{}, {}，移动CSV文件：{}", uploadInfo.getId(), uploadFile.getId(), command);
                    result = CommandUtil.execRemoteCommand(server, command);
                    CommandUtil.validResult(result);
                    return;
            }
            logger.info("测点数据文件处理{}, {}，解压文件：{}", uploadInfo.getId(), uploadFile.getId(), extractCommand);
            if (StrUtil.isNotBlank(extractCommand)) {
                result = CommandUtil.execRemoteCommand(server, extractCommand, uploadInfo.getId());
                if (StrUtil.isNotBlank(result.getError())) {
                    throw new ExtractException(result.getError());
                }
            }
        }

        private void importFiles() {
            if (isProcessInterrupted(uploadInfo.getId())) return;
            int size = importFiles.size();
            logger.info("测点数据文件处理{}, {} START, 导入 {} 文件", uploadInfo.getId(), uploadFile.getId(), size);
            CompletableFuture[] futures = new CompletableFuture[size];
            for (int i = 0; i < size; i++) {
                DataPointImportFile importFile = importFiles.get(i);
                futures[i] = CompletableFuture.runAsync(new ImportTask(uploadInfo, importFile), DEFAULT_EXECUTOR);
            }
            CompletableFuture.allOf(futures).thenAccept(v -> {
                if (isProcessInterrupted(uploadFile.getUploadId())) {
                    uploadFileDAO.update(null, new LambdaUpdateWrapper<DataPointUploadFile>()
                            .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.CANCEL.getCode())
                            .eq(DataPointUploadFile::getId, uploadFile.getId()));
                } else {
                    long count = importFileService.count(new LambdaUpdateWrapper<DataPointImportFile>()
                            .eq(DataPointImportFile::getUploadFileId, uploadFile.getId())
                            .ge(DataPointImportFile::getProcessState, UploadFileStateEnum.FAIL.getCode()));
                    if (count > 0) {
                        uploadFileDAO.update(null, new LambdaUpdateWrapper<DataPointUploadFile>()
                                .set(DataPointUploadFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                                .eq(DataPointUploadFile::getId, uploadFile.getId()));
                    }
                }
                logger.info("测点数据文件处理{}, {} FINISH, COST: {}", uploadInfo.getId(), uploadFile.getId(), System.currentTimeMillis() - startTime);
            }).whenComplete((v, e) -> {
                try {
                    deleteRemoteFile();
                    FileUtil.del(Paths.get(uploadFile.getFilePath()).getParent());
                    logger.info("测点数据文件处理{}, {}，删除本地文件：{}", uploadInfo.getId(), uploadFile.getId(), uploadFile.getFilePath());
                } catch (Exception ex) {
                    logger.error("测点数据文件处理{}, {}，删除文件异常：{}", uploadInfo.getId(), uploadFile.getId(), ex.getMessage());
                }
            });
        }

        private void deleteRemoteFile() throws IOException {
            // 注意：不能删除目录，会影响其他文件处理
            String command = "rm -rf " + transportDir;
            logger.info("测点数据文件处理{}, {}，删除TDEngine数据文件：{}", uploadInfo.getId(), uploadFile.getId(), command);
            CommandResult result = CommandUtil.execRemoteCommand(server, command);
            CommandUtil.validResult(result);
        }
    }

    class ImportTask implements Runnable {

        private static final String DOCKER_COMMAND_TEMPLATE = "docker exec %s %s";
        private static final String TAOS_DROP_TABLE_TEMPLATE = "taos -s 'DROP TABLE IF EXISTS %s.%s'";
        private static final String TAOS_CREATE_TABLE_TEMPLATE = "taos -s 'CREATE TABLE IF NOT EXISTS %s.%s (`DATETIME` TIMESTAMP, `VALUE` DOUBLE)'";
        private static final String TAOS_IMPORT_FILE_TEMPLATE = "taos -s \"INSERT INTO %s.%s File '%s'\"";

        private final DataPointUpload uploadInfo;
        private final DataPointImportFile importFile;
        private final Path imageFilePath;
        private final CommandServer server;

        private String dropTableCMDStr;
        private String createTableCMDStr;
        private String importTableCMDStr;

        public ImportTask(DataPointUpload uploadInfo, DataPointImportFile importFile) {
            this.uploadInfo = uploadInfo;
            this.importFile = importFile;
            this.imageFilePath = Paths.get(importPath, importFile.getUploadFileId().toString(), importFile.getUploadId().toString(), importFile.getFileName());
            this.server = new CommandServer(uploadInfo.getHost(), uploadInfo.getPort(), uploadInfo.getUsername(), RSAUtils.decode(uploadInfo.getPassword(), privateKey));
        }

        @Override
        public void run() {
            boolean success = true;
            try {
                checkImportFileType();
                startProcess();
                chooseCommand();
                dropTable();
                createTable();
                importFile();
            } catch (ProcessInterrupt e) {
                success = false;
                importFileService.update(new LambdaUpdateWrapper<DataPointImportFile>()
                        .set(DataPointImportFile::getProcessState, UploadFileStateEnum.CANCEL.getCode())
                        .set(DataPointImportFile::getProcessDesc, UploadFileStateEnum.CANCEL.getDesc())
                        .eq(DataPointImportFile::getId, importFile.getId()));
                logger.warn("测点数据文件处理{}, {}, {}，用户中断处理", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName());
            } catch (FileTypeException e) {
                success = false;
                importFileService.update(new LambdaUpdateWrapper<DataPointImportFile>()
                        .set(DataPointImportFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                        .set(DataPointImportFile::getProcessDesc, "文件格式不符合要求")
                        .eq(DataPointImportFile::getId, importFile.getId()));
            } catch (Exception e) {
                success = false;
                importFileService.update(new LambdaUpdateWrapper<DataPointImportFile>()
                        .set(DataPointImportFile::getProcessState, UploadFileStateEnum.FAIL.getCode())
                        .set(DataPointImportFile::getProcessDesc, transErrorMsg(e.getMessage()))
                        .eq(DataPointImportFile::getId, importFile.getId()));
                logger.error("测点数据文件导入失败", e);
            }
            if (!success) {
                try {
                    dropTable();
                } catch (IOException ex) {
                    logger.warn(String.format("测点数据文件处理%d, %d, %s，删除数据库表异常", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName()), ex);
                }
            }
        }

        private void startProcess() {
            importFileService.updateProcessState(importFile, UploadFileStateEnum.PROCESSING);
        }

        private void checkImportFileType() {
            String ext = importFile.getFileType();
            if (StrUtil.isBlank(ext) || !"CSV".equalsIgnoreCase(ext)) {
                logger.error("测点数据文件处理{},{},{}，导入文件格式不正确", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName());
                throw new FileTypeException();
            }
        }

        private void chooseCommand() throws IOException {
            String command = "docker ps | grep tdengine | awk '{ print $1 }'";
            CommandResult result = CommandUtil.execRemoteCommand(server, command);
            String tableName = FileUtil.mainName(importFile.getFileName());
            String dropTableCMD = String.format(TAOS_DROP_TABLE_TEMPLATE, uploadInfo.getDatabaseName(), tableName);
            String createTableCMD = String.format(TAOS_CREATE_TABLE_TEMPLATE, uploadInfo.getDatabaseName(), tableName);
            String importFileCMD = String.format(TAOS_IMPORT_FILE_TEMPLATE, uploadInfo.getDatabaseName(), tableName, imageFilePath);
            if (result.ok() && StrUtil.isNotBlank(result.getResult())) {
                String containerId = result.getResult().trim();
                dropTableCMDStr = String.format(DOCKER_COMMAND_TEMPLATE, containerId, dropTableCMD);
                createTableCMDStr = String.format(DOCKER_COMMAND_TEMPLATE, containerId, createTableCMD);
                importTableCMDStr = String.format(DOCKER_COMMAND_TEMPLATE, containerId, importFileCMD);
            } else {
                dropTableCMDStr = dropTableCMD;
                createTableCMDStr = createTableCMD;
                importTableCMDStr = importFileCMD;
            }
        }

        private void dropTable() throws IOException {
            logger.info("测点数据文件处理{},{},{}，删除数据库表：{}", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName(), dropTableCMDStr);
            CommandResult result = CommandUtil.execRemoteCommand(server, dropTableCMDStr);
            CommandUtil.validResult(result);
        }

        private void createTable() throws IOException {
            checkIfInterrupted(importFile.getUploadId());
            logger.info("测点数据文件处理{},{},{}，创建数据库表：{}", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName(), createTableCMDStr);
            CommandResult result = CommandUtil.execRemoteCommand(server, createTableCMDStr);
            CommandUtil.validResult(result);
        }

        private void importFile() throws IOException {
            checkIfInterrupted(importFile.getUploadId());
            logger.info("测点数据文件处理{},{},{}，导入文件：{}", importFile.getUploadId(), importFile.getUploadFileId(), importFile.getFileName(), importTableCMDStr);
            CommandResult result = CommandUtil.execRemoteCommand(server, importTableCMDStr, uploadInfo.getId());
            CommandUtil.validResult(result);
            importFile.setProcessState(UploadFileStateEnum.SUCCESS.getCode());
            importFileService.updateById(importFile);
        }

        private String transErrorMsg(String error) {
            if (error.contains("DB error")) {
                return "数据内容不符合要求";
            }
            return "系统异常";
        }

    }

    static class DefaultThreadFactory implements ThreadFactory {
        private static final AtomicInteger poolNumber = new AtomicInteger(1);
        private final ThreadGroup group;
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix;

        DefaultThreadFactory() {
            SecurityManager s = System.getSecurityManager();
            group = (s != null) ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
            namePrefix = "DP_Thread_" + poolNumber.getAndIncrement() + "_";
        }

        public Thread newThread(Runnable r) {
            Thread thread = new Thread(group, r, namePrefix + threadNumber.getAndIncrement(), 0);
            if (thread.isDaemon()) thread.setDaemon(false);
            if (thread.getPriority() != Thread.NORM_PRIORITY) thread.setPriority(Thread.NORM_PRIORITY);
            thread.setUncaughtExceptionHandler((t, e) -> logger.error("测点数据文件处理异常：", e));
            return thread;
        }
    }

    private static class IgnoreProcess extends RuntimeException {

        public IgnoreProcess() {
        }

        public IgnoreProcess(String msg) {
            super(msg);
        }
    }

    private static class ProcessInterrupt extends RuntimeException {

        public ProcessInterrupt() {
        }

        public ProcessInterrupt(String msg) {
            super(msg);
        }
    }

    private static class FileTypeException extends RuntimeException {

        public FileTypeException() {
        }
    }

    private static class SCPException extends RuntimeException {

        public SCPException() {
        }

        public SCPException(String msg) {
            super(msg);
        }
    }

    private static class ExtractException extends RuntimeException {

        public ExtractException() {
        }

        public ExtractException(String msg) {
            super(msg);
        }
    }

}
