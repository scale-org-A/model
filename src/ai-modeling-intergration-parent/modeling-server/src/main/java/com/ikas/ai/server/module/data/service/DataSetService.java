package com.ikas.ai.server.module.data.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.csv.CsvUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONValidator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.feign.RemoteResourceClient;
import com.ikas.ai.common.miniIO.MyMinioClient;
import com.ikas.ai.common.model.TriangleTunple;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.AsyncUtil;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.config.clickhouse.ClickHouseProperties;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.dao.DataSetDAO;
import com.ikas.ai.server.module.data.dao.DataSetFileDAO;
import com.ikas.ai.server.module.data.dao.DataSetReferenceDao;
import com.ikas.ai.server.module.data.dao.DataSetStoreDAO;
import com.ikas.ai.server.module.data.dto.DataSetDetailsDTO;
import com.ikas.ai.server.module.data.dto.DataSetResult;
import com.ikas.ai.server.module.data.dto.TableDefinitionDTO;
import com.ikas.ai.server.module.data.dto.request.*;
import com.ikas.ai.server.module.data.dto.response.DataSetListRespDTO;
import com.ikas.ai.server.module.data.dto.response.DataSetRespDTO;
import com.ikas.ai.server.module.data.dto.response.DataSetTreeRespDTO;
import com.ikas.ai.server.module.data.entity.*;
import com.ikas.ai.server.module.data.enums.*;
import com.ikas.ai.server.module.data.service.ploy.DsPloy;
import com.ikas.ai.server.module.data.service.ploy.DsPloyFactory;
import com.ikas.ai.server.module.data.utils.CharsetUtil;
import com.ikas.ai.server.module.flow.dao.ModelProcDefDao;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeExecDao;
import com.ikas.ai.server.module.flow.dao.PublishModeProcDao;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.model.ModelTableReference;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.ModelTableReferenceService;
import com.ikas.ai.server.module.model.dao.ModelAppDao;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.project.dao.ModelProjectDao;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import com.ikas.ai.utils.AuthUtil;
import com.ikas.ai.utils.FileUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.LineIterator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 数据集管理表(DataSource)表服务实现类
 * @author hubowei
 * @since 2022-06-23 15:38:53
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class DataSetService extends ServiceImpl<DataSetDAO, DataSet> {

    private static Pattern FILE_COLUMN_PATTERN = Pattern.compile("^(?![0-9|])[\\u4e00-\\u9fa5a-zA-Z\\u0370-\\u03FF_#（）【】|/℃+0-9]+$");
    private static final String COUNT = "count";
    private static final String COLUMN = "column";
    private static final String CORR_MATRIX = "CorrCalculation_corr_";
    private static final String CORR_INDEX = "corr_index";
    /**
     * 特殊时间格式 - 可使用配置文件映射
     */
    private static final String[] DATE_FORMATTER = {"yyyy/M/d H:m"};

    /**
     * 文件存放目录
     */
    @Value("${ikas.upload.path}")
    private String filePath;

    @Resource
    private MyMinioClient myMinioClient;
    @Resource
    private ClickHouseService clickHouseService;
    @Resource
    private ClickHouseProperties clickHouseProperties;
    @Resource
    private DataSetDAO dataSetDao;
    @Resource
    private DataSetStoreDAO dataSetStoreDao;
    @Resource
    private ModelProjectDao modelProjectDao;
    @Resource
    private ModelProcDefDao modelProcDefDao;
    @Resource
    private ModelAppDao modelAppDao;
    @Resource
    private DataSetFileDAO dataSetFileDao;
    @Resource
    private ModelProcNodeExecDao modelProcNodeExecDao;
    @Resource
    private DataSetReferenceDao referenceDao;
    @Resource
    private PublishModeProcDao publishModeProcDao;
    @Resource
    private DsPloyFactory dsPloyFactory;
    @Resource
    private ModelTableReferenceService modelTableReferenceService;
    @Resource
    private RemoteResourceClient resourceClient;


    /**
     * 从数据集拷贝
     *
     * @param dataSetCopyFromCollectionDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public DataSet createDatasetFromCollection(DataSetCopyFromCollectionDTO dataSetCopyFromCollectionDTO) {
        DataSet dataSet = new DataSet();
        dataSet.setModelProjectId(dataSetCopyFromCollectionDTO.getModelProjectId());
        dataSet.setName(dataSetCopyFromCollectionDTO.getDatasetName());
        dataSet.setType(DataSetTypeEnum.COPY_COLLECTION.getType());
        dataSet.setCreator(dataSetCopyFromCollectionDTO.getCreateName());
        dataSet.setTenantId(dataSetCopyFromCollectionDTO.getTenantId());
        dataSet.setUpdateTime(new Date());
        dataSet.setCreateTime(new Date());
        dataSet.setStatus(DataSetStatusEnum.WAIT.getCode());
        //保存数据到数据库
        dataSetDao.insert(dataSet);

        boolean existsTable = clickHouseService.checkIfExistsTable(dataSetCopyFromCollectionDTO.getCollectionName());
        if (!existsTable) {
            throw new BusinessException("复制的collection不存在");
        }
        DataSetStore dataSetStore = new DataSetStore();
        dataSetStore.setDataSetId(dataSet.getId());
        dataSetStore.setDataBase("jdbc:clickhouse://" + clickHouseProperties.getHost()  +"/" + clickHouseProperties.getDatabase());
        String collection = DataSetTypeEnum.COPY_COLLECTION.getPrefix() + dataSet.getId();
        dataSetStore.setCollection(collection);
        dataSetStore.setDistributeCollection(String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collection));

        DatasourceConfig config = buildDatasourceConfig(dataSet.getId(), dataSetCopyFromCollectionDTO);
        DsPloy ploy = dsPloyFactory.get(config.getDatasourceTypeId()).orElseThrow(() -> new BusinessException("暂时不支持导入该数据库"));
        Assert.isTrue(ploy.test(config), "数据源不存在, 请检查IP/用户名密码/表等配置信息是否正确");
        List<String> columns = StringUtil.rename(ploy.columns(config));
        dataSetStore.setColumns(JSONObject.toJSONString(columns));
        dataSetStoreDao.insert(dataSetStore);

        String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, dataSetStore.getDistributeCollection());
        RedisUtil.listRightPushAll(columnsKey, columns);

        AsyncUtil.call(() -> copyData(config, ploy, dataSetStore));
        return dataSet;
    }

    /**
     * 同步数据
     *
     * @param config  配置
     * @param ploy    策略
     * @param dataSetStore 数据存储信息
     * @author ly
     */
    public void copyData(DatasourceConfig config, DsPloy ploy, DataSetStore dataSetStore) {
        String collectionName = dataSetStore.getCollection();
        // 修改同步状态
        resetStatus(config.getDataSetId(), DataSetStatusEnum.PROCESSING.getCode());
        // 移除原有本地表和分布式表
        clickHouseService.dropTable(collectionName, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        clickHouseService.dropTable(dataSetStore.getDistributeCollection(), DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        TableDefinitionDTO tableDefinitionDTO = createTableDefinition(config, collectionName, dataSetStore.getDistributeCollection(), ploy);
        clickHouseService.createLocalTable(tableDefinitionDTO);
        clickHouseService.createClusterTable(tableDefinitionDTO);

        // 缓存清空
        RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, dataSetStore.getDistributeCollection()), 0);
        // copy遍历插入
        ploy.copy(config, (list, total) -> {
            if (CollUtil.isEmpty(list)) {
                return true;
            }
            int count = clickHouseService.batchInsert(dataSetStore.getDistributeCollection(), JSONObject.parseArray(dataSetStore.getColumns(), String.class), list);
            log.info("同步完成数据:{}", count);
            // 缓存
            RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, dataSetStore.getDistributeCollection()), total);
            return true;
        }, (conf, total) -> {
            resetStatus(conf.getDataSetId(), DataSetStatusEnum.SUCCESS.getCode());
            dataSetStore.setTotal(total);
            dataSetStoreDao.updateById(dataSetStore);
            addReference(dataSetStore.getDistributeCollection());
        }, DataSetSyncTypeEnum.ALL.getType());
    }

    private TableDefinitionDTO createTableDefinition(DatasourceConfig config, String collectionName, String distributeCollectionName, DsPloy ploy) {
        TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
        tableDefinitionDTO.setCluster(DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        tableDefinitionDTO.setClusterTableName(distributeCollectionName);
        tableDefinitionDTO.setLocalTableName(collectionName);
        tableDefinitionDTO.setEngine(DataSetConstants.CLICK_HOUSE_ENGINE);
        tableDefinitionDTO.setPrimaryKey(DataSetConstants.ID);
        tableDefinitionDTO.setOrderBy(DataSetConstants.ID);
        tableDefinitionDTO.setDatabase(config.getDbName());
        tableDefinitionDTO.setColumns(ploy.columnsType(config));
        tableDefinitionDTO.setColumnNullable(ploy.columnNullable(config));
        return tableDefinitionDTO;
    }

    private DatasourceConfig buildDatasourceConfig(long datasetId, DataSetCopyFromCollectionDTO dataSetCopyFromCollectionDTO) {
        DatasourceConfig config = new DatasourceConfig();
        config.setDatasourceTypeId(DataSourceTypeEnum.CLICK_HOUSE.code());
        config.setHost(clickHouseProperties.getHost());
        config.setDbName(clickHouseProperties.getDatabase());
        config.setDbTable(dataSetCopyFromCollectionDTO.getCollectionName());
        config.setUserName(clickHouseProperties.getUsername());
        config.setPassword(clickHouseProperties.getPassword());
        config.setModelProjectId(dataSetCopyFromCollectionDTO.getModelProjectId());
        config.setDataSetId(datasetId);
        config.setTimeout(1000l);
        return config;
    }

    /**
     * 导入离线数据 -- 新版
     * @param offlineFileDataReqDTO
     */
    @Transactional
    public void submitOfflineFileData(OfflineFileDataReqDTO offlineFileDataReqDTO) {
        EncodingTypeEnum typeEnum = EncodingTypeEnum.getEnumType(offlineFileDataReqDTO.getEncodingType());
        Assert.notNull(typeEnum, "文件编码类型错误");
        Long projectId = offlineFileDataReqDTO.getModelProjectId();
        String md5 = offlineFileDataReqDTO.getMd5();
        String encodingType = offlineFileDataReqDTO.getEncodingType();
        //先写入数据集记录到数据集表中
        DataSet dataSet = dataSetDao.queryByMd5(projectId, md5);
        if (null == dataSet) {
            DataSetAddSliceFileReqDTO dataSetPO = new DataSetAddSliceFileReqDTO();
            BeanUtil.copyProperties(offlineFileDataReqDTO, dataSetPO);
            dataSetPO.setTennantId(AuthUtil.getTenantId());
            dataSetPO.setUploader(AuthUtil.getUsername());
            dataSetPO.setUploadTime(new Date());
            dataSetPO.setName(offlineFileDataReqDTO.getFileName());
            dataSetPO.setFileType(offlineFileDataReqDTO.getExt());
            dataSet = buildDataSet(dataSetPO, offlineFileDataReqDTO.getBucket() + "/" + offlineFileDataReqDTO.getObjectName());
            //保存数据到数据库
            dataSetDao.insert(dataSet);
        } else {
            throw new BusinessException("数据集已经存在");
        }
        //然后再获取文件流解析数据写入到clickhouse数据库中
        DataSet finalDataSet = dataSet;
        Long dataSetId = finalDataSet.getId();
        AsyncUtil.call(() -> {
            try {
                // 修改同步状态
                resetStatus(dataSetId, DataSetStatusEnum.PROCESSING.getCode());

                String collection = DataSetTypeEnum.FILE.getPrefix() + finalDataSet.getId();
                String distributeCollection = String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collection);

                String bucket = offlineFileDataReqDTO.getBucket();
                String objectName = offlineFileDataReqDTO.getObjectName();
                String ext = offlineFileDataReqDTO.getExt();
                DataSetResult dataSetResult = null;
                switch (ext.toLowerCase()){
                    case "xls":
                    case "xlsx":
                        dataSetResult = readExcelFileData2CK(bucket, objectName,encodingType, collection, distributeCollection, dataSetId);
                        break;
                    case "csv":
                        dataSetResult = readCsvFileData2CK(bucket, objectName, encodingType,collection, distributeCollection, dataSetId);
                        break;
                    default:
                        throw new BusinessException("只支持CSV/Excel文件上传");
                }

                DataSetStore dataSetStore = dataSetStoreDao.selectByDataSetId(dataSetId);
                if(dataSetStore == null){
                    dataSetStore = new DataSetStore();
                    dataSetStore.setDataSetId(dataSetId);
                    dataSetStore.setDataBase("jdbc:clickhouse://" + clickHouseProperties.getHost()  +"/" + clickHouseProperties.getDatabase());
                    dataSetStore.setCollection(collection);
                    dataSetStore.setDistributeCollection(distributeCollection);
                    dataSetStore.setColumns(JSONUtil.toJsonStr(dataSetResult.getColumns()));
                    dataSetStore.setTotal(dataSetResult.getTotal());
                    dataSetStoreDao.insert(dataSetStore);
                }
                String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, distributeCollection);
                RedisUtil.listRightPushAll(columnsKey, dataSetResult.getColumns());

                //修改数据集状态
                resetStatus(dataSetId, DataSetStatusEnum.SUCCESS.getCode());
                addReference(distributeCollection);
            } catch (Exception e) {
                log.error("数据上传失败", e);
                saveClickHouseErrorMessage(dataSetId, (e.getMessage().length() > 1000 ? e.getMessage().substring(0, 1000) : e.getMessage()));
            }
        });
    }

    private LineIterator createLineIterator(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        return new LineIterator(reader);
    }

    /**
     * csv文件转换
     *
     * @param filePath
     * @return
     * @throws Exception
     */
    private DataSetResult readCsvFileData2CK(String bucket,String objectName,String encodingType, String collection, String distributeCollection, Long dataSetId) throws Exception {
        //上传过程中服务重启等例外出现
        clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        clickHouseService.dropTable(distributeCollection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        //获取minio远程文件
        InputStream inputstream = myMinioClient.getInputstream(bucket, objectName);

        LineIterator it = createLineIterator(inputstream);
        TriangleTunple<TableDefinitionDTO, List<String>, List<String>> triangleTunple = processCsvForTableDefinitionDTO(it, collection);
        TableDefinitionDTO tableDefinitionDTO = triangleTunple.getData1();
        List<String> columns = triangleTunple.getData2();
        List<String> oldColumns = triangleTunple.getData3();

        clickHouseService.createLocalTable(tableDefinitionDTO);
        clickHouseService.createClusterTable(tableDefinitionDTO);
        // 重新打开，从第二行开始读取
        LineIterator.closeQuietly(it);

        inputstream = myMinioClient.getInputstream(bucket, objectName);
        it = createLineIterator(inputstream);
        it.nextLine();

        AtomicLong atomicLong = new AtomicLong(1);
        try {
            processCsvFileSaveToClickHouse(distributeCollection, atomicLong, columns, oldColumns, it, tableDefinitionDTO.getColumns());
        } catch (Exception e) {
            log.error("解析csv失败", e);
            //如失败需回滚collection数据
            clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
            clickHouseService.dropTable(distributeCollection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
            saveClickHouseErrorMessage(dataSetId, (e.getMessage().length() > 1000 ? e.getMessage().substring(0, 1000) : e.getMessage()));
            throw new BusinessException("保存csv错误:" + e.getMessage());
        } finally {
            LineIterator.closeQuietly(it);
            if(inputstream != null){
                inputstream.close();
            }
        }
        log.info("总共读取行：{}", atomicLong.get());
        DataSetResult result = new DataSetResult();
        result.setColumns(columns);
        result.setTotal(atomicLong.get() - 1);
        //将clickhouse中最大的id设置到redis
        RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, distributeCollection), atomicLong.get() - 1);
        return result;
    }

    /**
     * csv文件转换
     *
     * @param filePath
     * @return
     * @throws Exception
     */
    private DataSetResult readExcelFileData2CK(String bucket, String objectName, String encodingType, String collection, String distributeCollection, Long dataSetId) throws Exception {
        //上传过程中服务重启等例外出现
        clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        clickHouseService.dropTable(distributeCollection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);

        //获取minio远程文件
        Map<String, List<Object>> listMap = myMinioClient.readExcelFile(bucket, objectName);

        TriangleTunple<TableDefinitionDTO, List<String>, List<String>> triangleTunple = processExcelForTableDefinitionDTO(listMap, collection);
        TableDefinitionDTO tableDefinitionDTO = triangleTunple.getData1();
        List<String> columns = triangleTunple.getData2();
        List<String> oldColumns = triangleTunple.getData3();

        clickHouseService.createLocalTable(tableDefinitionDTO);
        clickHouseService.createClusterTable(tableDefinitionDTO);

        AtomicLong atomicLong = new AtomicLong(1);
        try {
            processExcelFileSaveToClickHouse(distributeCollection, atomicLong, columns, oldColumns, listMap, tableDefinitionDTO.getColumns());
        } catch (Exception e) {
            log.error("解析csv失败", e);
            //如失败需回滚collection数据
            clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
            clickHouseService.dropTable(distributeCollection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
            saveClickHouseErrorMessage(dataSetId, (e.getMessage().length() > 1000 ? e.getMessage().substring(0, 1000) : e.getMessage()));
            throw new BusinessException("保存csv错误:" + e.getMessage());
        }
        log.info("总共读取行：{}", atomicLong.get());
        DataSetResult result = new DataSetResult();
        result.setColumns(columns);
        result.setTotal(atomicLong.get() - 1);
        //将clickhouse中最大的id设置到redis
        RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, distributeCollection), atomicLong.get() - 1);
        return result;
    }

    private DataSet buildDataSet(DataSetAddSliceFileReqDTO req, String fileUrl) {
        DataSet dataSet = new DataSet();
        dataSet.setModelProjectId(req.getModelProjectId());
        dataSet.setName(req.getName());
        dataSet.setType(DataSetTypeEnum.FILE.getType());
        dataSet.setMd5(req.getMd5());
        dataSet.setSliceCount(req.getSliceCount());
        dataSet.setCreator(req.getUploader());
        dataSet.setTenantId(req.getTennantId());
        dataSet.setStatus(DataSetStatusEnum.PROCESSING.getCode());
        dataSet.setUpdateTime(req.getUploadTime());
        dataSet.setCreateTime(req.getUploadTime());
        dataSet.setFileType(req.getFileType());
        dataSet.setFileName(req.getName());
        dataSet.setFilePath(fileUrl);
        return dataSet;
    }

    //读取Excel数据
    private TriangleTunple<TableDefinitionDTO, List<String>, List<String>> processExcelForTableDefinitionDTO(Map<String, List<Object>> listMap, String collectionName) {
        TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
        tableDefinitionDTO.setCluster(DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        tableDefinitionDTO.setClusterTableName(String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collectionName));
        tableDefinitionDTO.setLocalTableName(collectionName);
        tableDefinitionDTO.setEngine(DataSetConstants.CLICK_HOUSE_ENGINE);
        tableDefinitionDTO.setPrimaryKey(DataSetConstants.ID);
        tableDefinitionDTO.setOrderBy(DataSetConstants.ID);
        tableDefinitionDTO.setDatabase(clickHouseProperties.getDatabase());

        List<String> oldColumns = Lists.newArrayList();
        List<String> columns = Lists.newArrayList();
        columns.add(DataSetConstants.ID);
        tableDefinitionDTO.addColumnDefine(DataSetConstants.ID, CHDataTypeEnum.Int64);

        String columnLine;
        String firstDataLine;
        if (listMap.isEmpty()) {
            throw new BusinessException("文件无法读取第一行列名");
        }
        if (CollUtil.isEmpty(listMap.values())) {
            throw new BusinessException("文件无法读取第二行数据");
        }
        Set<String> keySet = listMap.keySet();

        for (String column : keySet) {
            List<Object> list = listMap.get(column);
            // 只取前100条记录进行类型判断，防止数据量过大
            String value = null;
            int length = list.size() > 100 ? 100 : list.size();
            for (int i = 0; i < length; i++) {
                value = list.get(i) + "";
                if (StringUtils.isNotEmpty(value)) {
                    break;
                }
            }

            if (!FILE_COLUMN_PATTERN.matcher(column).find()) {
                throw new BusinessException(String.format("列【%s】含有特殊字符(支持 中文、希腊字母、下划线、英文、数字、#、（）、【】、| 、/、℃、+， 且不能以数字和|开头（注意：其中括号为中文括号，非英文括号)", column));
            }

            // 修复数据集里面包含id的bug
            Map<String, Boolean> columnNullable = tableDefinitionDTO.getColumnNullable();
            if (!column.equals(DataSetConstants.ID)) {
                if (DataTypeEnum.BIGINT.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Int64);
                } else if (DataTypeEnum.DOUBLE.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Float64);
                } else if (DataTypeEnum.TIMESTAMP.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.DateTime);
                } else if (DataTypeEnum.DATE.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Date);
                } else {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.String);
                }
                columnNullable.put(column, true);
                columns.add(column);
            }
            oldColumns.add(column);
        }
        return TriangleTunple.of(tableDefinitionDTO, columns, oldColumns);
    }
    //读取csv数据
    private TriangleTunple<TableDefinitionDTO, List<String>, List<String>> processCsvForTableDefinitionDTO(LineIterator iterator, String collectionName) {
        TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
        tableDefinitionDTO.setCluster(DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        tableDefinitionDTO.setClusterTableName(String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collectionName));
        tableDefinitionDTO.setLocalTableName(collectionName);
        tableDefinitionDTO.setEngine(DataSetConstants.CLICK_HOUSE_ENGINE);
        tableDefinitionDTO.setPrimaryKey(DataSetConstants.ID);
        tableDefinitionDTO.setOrderBy(DataSetConstants.ID);
        tableDefinitionDTO.setDatabase(clickHouseProperties.getDatabase());

        List<String> columns = Lists.newArrayList();
        columns.add(DataSetConstants.ID);
        tableDefinitionDTO.addColumnDefine(DataSetConstants.ID, CHDataTypeEnum.Int64);

        List<String> oldColumns = Lists.newArrayList();

        String columnLine;
        if (iterator.hasNext()) {
            columnLine = iterator.nextLine();
        } else {
            throw new BusinessException("文件无法读取第一行列名");
        }
        if (!iterator.hasNext()) {
            throw new BusinessException("文件无法读取第二行数据");
        }
        List<String> columnList = Arrays.asList(columnLine.split(","));
        Map<String, List<String>> dataMap = Maps.newHashMap();

        int size = 0;
        while (iterator.hasNext()) {
            size ++;
            // 只取前100条记录进行类型判断，防止数据量过大
            if (size > 100) {
                break;
            }
            String dataLine = iterator.nextLine();
            List<String> valueList = Arrays.asList(dataLine.split(","));
            for (int i = 0 ; i < columnList.size(); i ++) {
                String column = columnList.get(i);
                if (!dataMap.containsKey(column)) {
                    dataMap.put(column, Lists.newArrayList());
                }
                if (valueList.size() < i + 1 ||StringUtils.isEmpty(valueList.get(i))) {
                    dataMap.get(column).add("");
                } else {
                    dataMap.get(column).add(valueList.get(i));
                }
            }
        }

        for (int i = 0 ; i < columnList.size(); i ++) {
            String column = columnList.get(i);
            List<String> list = dataMap.get(column);
            String value = null;
            for (int j = 0; j < list.size(); j++) {
                value = list.get(j);
                if (StringUtils.isNotEmpty(value)) {
                    break;
                }
            }

            if (!FILE_COLUMN_PATTERN.matcher(column).find()) {
                throw new BusinessException(String.format("列【%s】含有特殊字符(支持 中文、希腊字母、下划线、英文、数字、#、（）、【】、| 、/、℃、+， 且不能以数字和|开头（注意：其中括号为中文括号，非英文括号)", column));
            }

            // 修复数据集里面包含id的bug
            Map<String, Boolean> columnNullable = tableDefinitionDTO.getColumnNullable();
            if (!column.equals(DataSetConstants.ID)) {
                if (DataTypeEnum.BIGINT.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Int64);
                } else if (DataTypeEnum.DOUBLE.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Float64);
                } else if (DataTypeEnum.TIMESTAMP.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.DateTime);
                } else if (DataTypeEnum.DATE.valid(value)) {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.Date);
                } else {
                    tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.String);
                }
                columnNullable.put(column, true);
                columns.add(column);
            }
            oldColumns.add(column);
        }
        return TriangleTunple.of(tableDefinitionDTO, columns, oldColumns);
    }

    //写入excel数据到ck数据库中
    private void processExcelFileSaveToClickHouse(String tableName, AtomicLong atomicLong, List<String> columns, List<String> oldColumns, Map<String, List<Object>> listMap, Map<String, CHDataTypeEnum> column2Type) {
        Integer index = 0;
        JSONArray jsonArray = new JSONArray();
        Collection<List<Object>> values = listMap.values();
        List<List<Object>> valueListList = convertMapToListOfLists(listMap);
        for (List<Object> valueList : valueListList) {
            List<String> entryValue = valueList.stream().map(item -> item + "").collect(Collectors.toList());
            JSONObject jsonObject = createData(atomicLong, oldColumns, entryValue, column2Type);
            jsonArray.add(jsonObject);
            index++;
            if (index * columns.size() >= DataSetConstants.CLICK_HOUSE_PAGE_SIZE) {
                clickHouseService.insertDataForJdbc(tableName, columns, jsonArray);
                log.info("批次插入数量为：{}", index);
                index = 1;
                jsonArray = new JSONArray();
            }
        }
        //处理最后一页
        if (!CollectionUtil.isEmpty(jsonArray)) {
            clickHouseService.insertDataForJdbc(tableName, columns, jsonArray);
            log.info("最后批次插入数量为:{}", jsonArray.size());
        }
    }

    /**
     * 将Map转换为List<List<Object>>，每一行包含各列对应位置的值。
     * @param listMap 原始的Map
     * @return 转换后的List<List<Object>>
     */
    public static List<List<Object>> convertMapToListOfLists(Map<String, List<Object>> listMap) {
        // 检查所有列是否长度一致
        int expectedSize = -1;
        for (List<Object> values : listMap.values()) {
            if (expectedSize == -1) {
                expectedSize = values.size();
            } else if (values.size() != expectedSize) {
                throw new IllegalArgumentException("所有的列需有相同的元素个数");
            }
        }

        // 创建结果List
        List<List<Object>> resultList = new ArrayList<>();
        for (int i = 0; i < expectedSize; i++) {
            List<Object> row = new ArrayList<>();
            for (List<Object> values : listMap.values()) {
                row.add(values.get(i));
            }
            resultList.add(row);
        }

        return resultList;
    }

    //写入csv文件到ck数据库中
    private void processCsvFileSaveToClickHouse(String collection, AtomicLong atomicLong, List<String> columns, List<String> oldColumns, LineIterator iterator, Map<String, CHDataTypeEnum> column2Type) {
        Integer index = 0;
        JSONArray jsonArray = new JSONArray();
        do {
            List<String> valueList = Arrays.asList(iterator.nextLine().split(","));
            jsonArray.add(createData(atomicLong, oldColumns, valueList, column2Type));
            index++;
            if (index * columns.size() >= DataSetConstants.CLICK_HOUSE_PAGE_SIZE) {
                clickHouseService.insertDataForJdbc(collection, columns, jsonArray);
                log.info("批次插入数量为：{}", index);
                index = 1;
                jsonArray = new JSONArray();
            }
        } while (iterator.hasNext());
        //处理最后一页
        if (!CollectionUtil.isEmpty(jsonArray)) {
            clickHouseService.insertDataForJdbc(collection, columns, jsonArray);
            log.info("最后批次插入数量为:{}", jsonArray.size());
        }
    }

    private JSONObject createData(AtomicLong atomicLong, List<String> oldColumns, List<String> valueList, Map<String, CHDataTypeEnum> column2Type) {
        JSONObject result = new JSONObject();
        result.put(DataSetConstants.ID, atomicLong.getAndIncrement());

        if(oldColumns.size() > valueList.size()){
            log.info(String.format("数据格式不正确,第%d行出现问题，需要%d列，实际只有%d列,自动填充null值", atomicLong.get(), oldColumns.size(), valueList.size()));
            valueList = autoFillValue(oldColumns, valueList);
            log.info(String.format("填充后的列值为：%s", valueList.toString()));
        }
        for (int i = 0; i < oldColumns.size(); i++) {
            // 修复数据集里面包含id的bug
            if (oldColumns.get(i).equals(DataSetConstants.ID)) {
                continue;
            }
            // 全部使用字符串保存(clickhouse列都是固定类型，如果csv存在同一列，既出现字符串，又出现数字或者出现整形和浮点，造成列类型无法准确识别)
            String k = StringUtils.trimToEmpty(StringUtil.specialUnicode(oldColumns.get(i)));
            String v = null;
            if(!StringUtils.isEmpty(valueList.get(i))){
                v = StringUtils.trimToEmpty(StringUtil.specialUnicode(valueList.get(i)));
            }

            Object value;
            if (StringUtils.isEmpty(v)) {
                value = null;
            } else if (column2Type.get(k) == CHDataTypeEnum.Int64) {
                value = Long.valueOf(v);
            } else if (column2Type.get(k) == CHDataTypeEnum.Float64) {
                value = Double.valueOf(v);
            } else if (column2Type.get(k) == CHDataTypeEnum.Date) {
                value = DataTypeEnum.DATE.convert(v);
            } else if (column2Type.get(k) == CHDataTypeEnum.DateTime) {
                value = DataTypeEnum.TIMESTAMP.convert(v);
            } else {
                value = v;
            }
            result.put(k, value);
        }
        return result;
    }

    private List<String> autoFillValue(List<String> oldColumns, List<String> valueList) {
        List<String> newValueList = new ArrayList<>(valueList);
        while (oldColumns.size() > newValueList.size()) {
            newValueList.add(null);
        }
        return newValueList;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveClickHouseErrorMessage(Long dataSetId, String message) {
        DataSet dataSet = new DataSet();
        dataSet.setId(dataSetId);
        dataSet.setStatus(DataSetStatusEnum.ERROR.getCode());
        dataSet.setErrMsg(message);
        dataSet.setUpdateTime(new Date());
        dataSetDao.updateById(dataSet);
    }

    /**
     * 读取数据集
     *
     * @param collectionName
     * @param pageNum
     * @param pageSize
     * @return
     */
    public Map dataViewByClickHouse(String collectionName, Long pageNum, Long pageSize) {
        Map<String, Object> map = Maps.newHashMap();

        String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, collectionName);
        List<String> columns = RedisUtil.listAll(columnsKey);
        if (CollectionUtils.isEmpty(columns)) {
            DataSetStore dataSetStore = dataSetStoreDao.getDataStoreByCollectionName(collectionName);
            if (Objects.isNull(dataSetStore)) {
                columns = Collections.emptyList();
            } else {
                columns = JSONArray.parseArray(dataSetStore.getColumns(), String.class);
            }
        }

        columns = columns.stream().filter(t -> !DataSetConstants.ID.equals(t)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(columns)) {
            throw new BusinessException("数据集无有效列");
        }
        map.put("columns", columns);

        Long totalCount = RedisUtil.getLong(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, collectionName));
        if (null == totalCount || totalCount <= 0) {
            totalCount = clickHouseService.count(collectionName);
            //预估数量作为缓存数量
            RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, collectionName), totalCount);
        }
        map.put("total", totalCount);
        if (totalCount == 0) {
            map.put("list", new ArrayList<>());
        } else {
            // 第一个参数 从 0 开始
            long startIndex = (pageNum - 1) * pageSize + 1;
            JSONArray data = clickHouseService.selectData(collectionName, startIndex, startIndex + pageSize);
            data.forEach(p -> {
                JSONObject jsonObject = (JSONObject) p;
                if (jsonObject.containsKey(DataSetConstants.ID)) {
                    jsonObject.remove(DataSetConstants.ID);
                }
            });
            map.put("list", data);
        }
        return map;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        ids.forEach(id -> {
            DataSet dataSet = dataSetDao.selectById(id);
            if (null == dataSet) {
                throw new BusinessException("数据集错误");
            }
            dataSetDao.deleteById(id);
            LambdaQueryWrapper<DataSetStore> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DataSetStore::getDataSetId, id);
            DataSetStore dataSetStore = dataSetStoreDao.selectOne(queryWrapper);
            if (null != dataSetStore) {
                if (!tryDeleteTableName(dataSet.getType(), dataSetStore.getDistributeCollection())) {
                    return;
                }
                dataSetStoreDao.deleteById(dataSetStore.getId());
                removeReference(dataSetStore.getDistributeCollection());
            }
            if (DataSetTypeEnum.FILE.getType() == dataSet.getType()) {
                List<DataSetFile> dataSetFileList = dataSetFileDao.listByDataSetId(id);
                if (!CollectionUtils.isEmpty(dataSetFileList)) {
                    FileUtil.deleteFolder(new File(dataSetFileList.get(0).getFilePath()).getParent());
                }
            }
            dataSetFileDao.deleteByDataSetId(id);
        });
    }

    public boolean tryDeleteTableName(Integer type, String tableName) {
        List<ModelTableReference> procList = modelTableReferenceService.getModelTableReference(type, ModelTableReferenceService.REFERENCE_TYPE_FLOW, tableName);
        if (!CollectionUtils.isEmpty(procList)) {
            List<Long> modelProcDefIds = procList.stream().map(ModelTableReference::getReferenceId).collect(Collectors.toList());
            List<ModelProcDef> modelProcDefList = modelProcDefDao.selectBatchIds(modelProcDefIds);
            List<Long> projectIds = modelProcDefList.stream().map(ModelProcDef::getModelProjectId).collect(Collectors.toList());
            Map<Long, ModelProject> projectMap = modelProjectDao.selectBatchIds(projectIds).stream().collect(Collectors.toMap(ModelProject::getId, Function.identity()));
            String name = modelProcDefList.stream().map(p -> {
                ModelProject project = projectMap.get(p.getModelProjectId());
                String tip;
                if (Objects.nonNull(project)) {
                    tip =  "\"" + projectMap.get(p.getModelProjectId()).getName() + "\"工程" + "\"" + p.getName() + "\"流程";
                } else {
                    tip = "\"" + p.getName() + "\"流程";
                }
                return "【" + tip + "】";
            }).collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据集，数据集已被" + name + "使用，请修改相关流程");
        }
        List<ModelTableReference> appList = modelTableReferenceService.getModelTableReference(type, ModelTableReferenceService.REFERENCE_TYPE_APP, tableName);
        if (!CollectionUtils.isEmpty(appList)) {
            List<Long> publishIds = appList.stream().map(ModelTableReference::getReferenceId).collect(Collectors.toList());
            List<ModelApp> modelApps = getModelAppByPublishModelProcIds(publishIds);
            String name = modelApps.stream().map(p -> "【" + p.getName() +"】").collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据集，数据集已被应用" + name + "使用，请修改相关应用");
        }
        return true;
    }

    public List<DataSetListRespDTO> dataSetByTypeList(Long modelProjectId, Integer type) {
        List<DataSetListRespDTO> resultList = new ArrayList<>();
        Assert.notNull(modelProjectId, "项目ID不能为空");
        LambdaQueryWrapper<DataSet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataSet::getModelProjectId, modelProjectId);
        DataSetTypeEnum dataSetTypeEnum = DataSetTypeEnum.getEnumType(type);
        if (null == dataSetTypeEnum) {
            throw new BusinessException("数据类型错误");
        }
        queryWrapper.in(DataSet::getType, type);
        List<DataSet> dataSetList = dataSetDao.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(dataSetList)) {
            Map<Long, String> nameMap = mapCollectionName(dataSetList);
            return dataSetList.stream().map(p -> {
                DataSetListRespDTO dto = new DataSetListRespDTO();
                dto.setId(p.getId());
                dto.setType(p.getType());
                dto.setName(p.getName());
                dto.setStatus(p.getStatus());
                dto.setErrMsg(p.getErrMsg());
                dto.setTableName(nameMap.getOrDefault(p.getId(), StrUtil.EMPTY));
                return dto;
            }).collect(Collectors.toList());
        }
        return resultList;
    }

    /**
     * 获取对应的集合名称
     *
     * @param sets 配置列表
     * @return java.util.Map<java.lang.Long, java.lang.String>
     * @author ly
     */
    private Map<Long, String> mapCollectionName(List<DataSet> sets) {
        Set<Long> setIds = sets.stream().map(DataSet::getId)
                .collect(Collectors.toSet());
        if (setIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, String> nameMap = dataSetStoreDao.listCollectionNames(setIds).stream().collect(
                Collectors.toMap(DataSetStore::getDataSetId, DataSetStore::getDistributeCollection, (v1, v2) -> v2));
        return nameMap;
    }

    public List<DataSetTreeRespDTO> dataSetList(Long modelProjectId) {
        Assert.notNull(modelProjectId, "项目ID不能为空");
        List<DataSetJoinStore> dataSetList = dataSetDao.listByProjectId(modelProjectId);
        Map<Integer, List<DataSetJoinStore>> collect = dataSetList.stream()
                .collect(Collectors.groupingBy(DataSetJoinStore::getType));
        List<DataSetTreeRespDTO> dataSetTreeRespDTOList = new ArrayList<>();
        collect.forEach((k, v) -> {
            DataSetTreeRespDTO dataSetTreeRespDTO = new DataSetTreeRespDTO();
            List<DataSetRespDTO> respDTOList = new ArrayList<>();
            v.forEach(p -> {
                DataSetRespDTO dto = new DataSetRespDTO();
                dto.setTableName(p.getDistributeCollection());
                dto.setName(p.getName());
                dto.setId(p.getId());
                respDTOList.add(dto);
            });
            dataSetTreeRespDTO.setType(k);
            dataSetTreeRespDTO.setList(respDTOList);
            dataSetTreeRespDTOList.add(dataSetTreeRespDTO);

        });
        return dataSetTreeRespDTOList;
    }

    public String columns(Long datasetId) {
        DataSet dataSet = dataSetDao.selectById(datasetId);
        if (null == dataSet) {
            throw new BusinessException("数据集错误");
        }
        LambdaQueryWrapper<DataSetStore> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataSetStore::getDataSetId, datasetId);
        DataSetStore dataSetStore = dataSetStoreDao.selectOne(queryWrapper);
        if (null == dataSetStore) {
            throw new BusinessException("数据集错误");
        }
        if (StringUtils.isBlank(dataSetStore.getColumns())) {
            return "";
        } else {
            return JSONObject.toJSONString(JSONObject.parseArray(dataSetStore.getColumns()).stream()
                    .filter(p -> !DataSetConstants.ID.equals(p)).collect(Collectors.toList()));
        }
    }

    public String columns(String collectionName) {
        String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, collectionName);
        List<Object> columns = Optional.ofNullable(RedisUtil.listAll(columnsKey)).orElse(Collections.emptyList()).stream().filter(t -> !DataSetConstants.ID.equals(t)).collect(Collectors.toList());
        return JSONObject.toJSONString(columns);
    }

    public List<DataSet> getByModelProjectId(Long id) {
        LambdaQueryChainWrapper<DataSet> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(dataSetDao);
        return lambdaQueryChainWrapper.eq(DataSet::getModelProjectId, id)
                .list();
    }

    public Map dataViewByCollectionName(DataCollectionReqDTO dto) {
        Map<String, Object> map = Maps.newHashMap();
        map.put("list", new ArrayList<>());
        map.put("total", 0L);
        map.put("columns", "");

        String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, dto.getCollection());
        List<String> columns = Optional.ofNullable(RedisUtil.listAll(columnsKey)).orElse(Collections.emptyList()).stream().filter(t -> !DataSetConstants.ID.equals(t)).map(m -> (String)m).collect(Collectors.toList());
        String key = String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, dto.getCollection());
        Long totalCount = Optional.ofNullable(RedisUtil.getLong(key)).orElse(0l);

        //缓存中没有从数据库中取
        if (CollectionUtils.isEmpty(columns) || totalCount == 0) {
            ModelProcNodeExec modelProcNodeExec = getModelProcNodeExec(dto);
            if (StringUtils.isNotEmpty(modelProcNodeExec.getCollectionColumnMap())) {
                JSONValidator validator = JSONValidator.from(modelProcNodeExec.getCollectionColumnMap());
                if (!validator.validate()) {
                    log.error("读取的数据不是json格式数据:{}", modelProcNodeExec.getCollectionColumnMap());
                    return map;
                }
                JSONObject jsonObject = JSONObject.parseObject(modelProcNodeExec.getCollectionColumnMap());
                if (null == jsonObject) {
                    log.info("jsonObject-tableInfo:{}", jsonObject);
                    return map;
                }
                JSONObject data = (JSONObject) jsonObject.get(dto.getCollection());
                if (null == data) {
                    log.info("data:{}", data);
                    return map;
                }
                totalCount = ((Integer) data.get(COUNT)).longValue();
                List<String> list = JSONArray.parseArray(JSONObject.toJSONString(data.get(COLUMN)), String.class);
                columns = list.stream().filter(t -> !DataSetConstants.ID.equals(t)).collect(Collectors.toList());
            }
        }
        map.put("columns", JSONObject.toJSONString(columns));
        if (CollectionUtils.isEmpty(columns)) {
            throw new BusinessException("数据集无有效列");
        }
        if (totalCount == 0) {
            return map;
        }

        // 第一个参数 从 0 开始
        long startIndex = (dto.getPageNum() - 1) * dto.getPageSize() + 1;
        long endIndex = startIndex + dto.getPageSize().longValue();
        JSONArray data;
        // corr矩阵
        if (dto.getCollection().startsWith(CORR_MATRIX)) {
            data = clickHouseService.selectData(dto.getCollection(), startIndex, endIndex);
            data = findPageForCorrMatrix(data, columns, (int)startIndex -1, (int)(endIndex));
        } else {
            data = clickHouseService.selectData(dto.getCollection(), startIndex, endIndex);
        }

        data.forEach(p -> {
            JSONObject jsonObject = (JSONObject) p;
            if (null != jsonObject.get(DataSetConstants.ID)) {
                jsonObject.remove(DataSetConstants.ID);
            }
        });
        map.put("list", data);
        map.put("total", totalCount);
        return map;
    }

    /**
     * 分页获取corr_matrix数据
     *
     * @param all
     * @param columns
     * @param startIndex
     * @param endIndex
     * @return
     */
    private JSONArray findPageForCorrMatrix(JSONArray all, List<String> columns, int startIndex, int endIndex) {
        columns = new ArrayList<>(columns);
        columns.remove(CORR_INDEX);
        if (startIndex >= columns.size()) {
            throw new BusinessException("无法获取该分页数据");
        }
        JSONArray jsonArray = new JSONArray();
        List<String> selectColumn = columns.subList(startIndex, endIndex > columns.size() ? columns.size() : endIndex);
        for (String column : selectColumn) {
            for (int i = 0; i < all.size(); i ++ ) {
                if (all.getJSONObject(i).get(CORR_INDEX).equals(column)) {
                    jsonArray.add(all.getJSONObject(i));
                }
            }
        }
        return jsonArray;
    }

    private ModelProcNodeExec getModelProcNodeExec(DataCollectionReqDTO dto) {
        LambdaQueryWrapper<ModelProcNodeExec> queryWrapper = new LambdaQueryWrapper<ModelProcNodeExec>();
        queryWrapper.eq(ModelProcNodeExec::getModelProcDefId, dto.getModelProcDefId());
        queryWrapper.eq(ModelProcNodeExec::getModelProcInstanceId, dto.getModelProcInstanceId());
        queryWrapper.eq(ModelProcNodeExec::getModelProcNodeId, dto.getModelProcNodeId());
        ModelProcNodeExec modelProcNodeExec = modelProcNodeExecDao.selectOne(queryWrapper);
        if (null == modelProcNodeExec) {
            throw new BusinessException("参数错误");
        }
        return modelProcNodeExec;
    }

    /**
     * 重置同步状态
     * @param id 配置id
     * @author ly
     */
    public void resetStatus(Long id, Integer status) {
        DataSet set = new DataSet();
        set.setId(id);
        set.setStatus(status);
        set.setErrMsg("");
        set.setUpdateTime(new Date());
        updateById(set);
    }

    public void resetStatus(Long id, Integer status, String message) {
        DataSet set = new DataSet();
        set.setId(id);
        set.setStatus(status);
        set.setErrMsg(message);
        set.setUpdateTime(new Date());
        updateById(set);
    }

    /**
     * 下载数据集
     *
     * @param response
     * @param dto
     */
    @SneakyThrows
    public void downLoadCollection(HttpServletResponse response, DownLoadFromCollectionDTO dto) {
        if (!clickHouseService.checkIfExistsTable(dto.getCollectionName())) {
            throw new BusinessException("下载的数据集不存在");
        }
        long count = clickHouseService.count(dto.getCollectionName());
        if (count == 0) {
            throw new BusinessException("数据源中无数据");
        }
        JSONArray dataList = clickHouseService.selectAllData(dto.getCollectionName());
        log.info("总数：{}", dataList.size());
        try {
            String fileName = URLEncoder.encode(dto.getDatasetName(), "UTF-8").replaceAll("\\+", "%20");
            String downLoadFilePath = filePath + File.separator + fileName + ".csv";
            File file = new File(downLoadFilePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            //将数据，写入到 文件里面。
            CsvUtil.getWriter(file, Charset.forName("UTF-8")).writeBeans(dataList).close();
            FileUtil.downLoad(response, downLoadFilePath, false);
            //将该文件删除
            file.delete();
        } catch (Exception e) {
            // 重置response
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<String, String>();
            map.put("status", "failure");
            map.put("message", "下载文件失败" + e.getMessage());
            JSONObject jsonObject = new JSONObject();
            response.getWriter().println(jsonObject.toJSONString());
        }

    }

    public int removeReference(String tableName) {
        DataSetReference dataSetReference = referenceDao.selectOne(new QueryWrapper<DataSetReference>().eq("table_name", tableName));
        if (dataSetReference != null) {
            Integer referenceCount = dataSetReference.getReferenceCount();
            if (referenceCount == 1) {
                // 直接删除
                referenceDao.deleteById(dataSetReference);
                // 删除clickhouse表
                String localTableName = tableName.substring(0, tableName.length() - 4);
                clickHouseService.dropTable(localTableName, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                clickHouseService.dropTable(tableName, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                //清除redis中值
                RedisUtil.del(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, tableName));
                RedisUtil.del(String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, tableName));
                return 0;
            } else {
                // 引用数量-1
                dataSetReference.setReferenceCount(referenceCount - 1);
                referenceDao.updateById(dataSetReference);
                return dataSetReference.getReferenceCount();
            }
        }
        return 0;
    }

    public int addReference(String tableName) {
        DataSetReference dataSetReference = referenceDao.selectOne(new QueryWrapper<DataSetReference>().eq("table_name", tableName));
        if (dataSetReference != null) {
            Integer referenceCount = dataSetReference.getReferenceCount();
            // 引用数量-1
            dataSetReference.setReferenceCount(referenceCount + 1);
            referenceDao.updateById(dataSetReference);
            return dataSetReference.getReferenceCount();
        } else {
            DataSetReference reference = new DataSetReference();
            reference.setTableName(tableName);
            reference.setReferenceCount(1);
            referenceDao.insert(reference);
            return 1;
        }
    }

    public boolean tryDeleteDataSource(Long dataSourceId) {
        //1、判断dataSourceId有没有被某个流程使用
        List<ModelProcDef> modelProcDefs = modelProcDefDao.queryProcDefForDataSource(String.valueOf(dataSourceId));
        if (!CollectionUtils.isEmpty(modelProcDefs)) {
            List<Long> projectIds = modelProcDefs.stream().map(ModelProcDef::getModelProjectId).collect(Collectors.toList());
            Map<Long, ModelProject> projectMap = modelProjectDao.selectBatchIds(projectIds).stream().collect(Collectors.toMap(ModelProject::getId, Function.identity()));
            String modelProcDefNames = modelProcDefs.stream().map(p -> {
                ModelProject project = projectMap.get(p.getModelProjectId());
                String tip;
                if (Objects.nonNull(project)) {
                    tip =  "\"" + projectMap.get(p.getModelProjectId()).getName() + "\"工程" + "\"" + p.getName() + "\"流程";
                } else {
                    tip = "\"" + p.getName() + "\"流程";
                }
                return "【" + tip + "】";
            }).collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据源，该数据源已被" + modelProcDefNames + "使用，请修改相关流程");
        }
        //2、判断dataSourceId有没有被某个已发布流程使用
        List<PublishModelProc> publishModelProcs = publishModeProcDao.queryPublishModelProcByDataSourceId(String.valueOf(dataSourceId));
        if (!CollectionUtils.isEmpty(publishModelProcs)) {
            List<ModelApp> apps = getModelAppByPublishModelProcIds(publishModelProcs.stream().map(PublishModelProc::getId).collect(Collectors.toList()));
            String appNames = apps.stream().map(p -> p.getName()).collect(Collectors.toList()).stream().map(String::valueOf).collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据源，该数据源已被" + appNames + "使用，请修改相关应用");
        }
        //否则可以删除
        return true;
    }

    private List<ModelApp> getModelAppByPublishModelProcIds(List<Long> versionIds) {
        LambdaQueryWrapper<ModelApp> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ModelApp::getVersionId, versionIds);
        return modelAppDao.selectList(queryWrapper);
    }

    public boolean tryDeleteDataView(Long dataViewId) {
        //1、判断 dataViewId 有没有被某个流程使用
        List<ModelProcDef> modelProcDefs = modelProcDefDao.queryProcDefForDataView(String.valueOf(dataViewId));
        if (!CollectionUtils.isEmpty(modelProcDefs)) {
            List<Long> projectIds = modelProcDefs.stream().map(ModelProcDef::getModelProjectId).collect(Collectors.toList());
            Map<Long, ModelProject> projectMap = modelProjectDao.selectBatchIds(projectIds).stream().collect(Collectors.toMap(ModelProject::getId, Function.identity()));
            String modelProcDefNames = modelProcDefs.stream().map(p -> {
                ModelProject project = projectMap.get(p.getModelProjectId());
                String tip;
                if (Objects.nonNull(project)) {
                    tip =  "\"" + projectMap.get(p.getModelProjectId()).getName() + "\"工程" + "\"" + p.getName() + "\"流程";
                } else {
                    tip = "\"" + p.getName() + "\"流程";
                }
                return "【" + tip + "】";
            }).collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据视图，该数据视图已被" + modelProcDefNames + "使用，请修改相关流程");
        }
        //2、判断dataSourceId有没有被某个已发布流程使用
        List<PublishModelProc> publishModelProcs = publishModeProcDao.queryPublishModelProcByDataViewId(String.valueOf(dataViewId));
        if (!CollectionUtils.isEmpty(publishModelProcs)) {
            List<ModelApp> apps = getModelAppByPublishModelProcIds(publishModelProcs.stream().map(PublishModelProc::getId).collect(Collectors.toList()));
            String appNames = apps.stream().map(p -> "【" + p.getName() + "】").collect(Collectors.joining(", "));
            throw new BusinessException("只能删除未被使用的数据视图，该数据视图已被" + appNames + "使用，请修改相关应用");
        }
        //否则可以删除
        return true;
    }

    public String detectFileCharset(MultipartFile file) {
        try {
            return CharsetUtil.getCharset(file);
        } catch (IOException e) {
            throw new BusinessException("文件编码错误",e);
        }
    }

    /**
     * 查询数据源信息
     * @param dataSetId
     * @return
     */
    public JSONObject selectDataSource(Long dataSetId) {
        JSONObject jsonObject = dataSetDao.selectDataSource(dataSetId);
        return jsonObject;
    }


    public DataSetDetailsDTO details(String id) {
        JSONObject dataSetByClusterTableName = resourceClient.getDataSetByClusterTableName(id);
        DataSetDetailsDTO dataSetDetailsDTO = new DataSetDetailsDTO();
        if (dataSetByClusterTableName != null && dataSetByClusterTableName.getInteger("code") == 200) {
            JSONObject data = dataSetByClusterTableName.getJSONObject("data");
            dataSetDetailsDTO.setId(data.getLong("id"));
            dataSetDetailsDTO.setName(data.getString("name"));
            dataSetDetailsDTO.setTableName(data.getString("tableName"));
            dataSetDetailsDTO.setType(data.getInteger("type"));
            return dataSetDetailsDTO;
        }
        DataSetJoinStore dataSetJoinStore = dataSetDao.getByDataSetId(Long.parseLong(id));
        if (dataSetJoinStore != null) {
            dataSetDetailsDTO.setId(dataSetJoinStore.getId());
            dataSetDetailsDTO.setName(dataSetJoinStore.getName());
            dataSetDetailsDTO.setTableName(dataSetJoinStore.getDistributeCollection());
            dataSetDetailsDTO.setType(dataSetJoinStore.getType());
            return dataSetDetailsDTO;
        }
        return null;
    }
}

