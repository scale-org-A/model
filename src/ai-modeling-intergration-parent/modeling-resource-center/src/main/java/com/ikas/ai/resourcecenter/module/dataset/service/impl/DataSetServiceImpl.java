package com.ikas.ai.resourcecenter.module.dataset.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.MapDifference;
import com.google.common.collect.Maps;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteDataXApiService;
import com.ikas.ai.common.feign.RemoteResourceReferenceClient;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.LocalDateTimeUtil;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.dataset.configs.ClickHouseTypeMappingConfig;
import com.ikas.ai.resourcecenter.module.dataset.configs.DataXJobConfig;
import com.ikas.ai.resourcecenter.module.dataset.dao.DataSetDAO;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.DataSetSaveDTO;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.FieldConfig;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.JoinSetting;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSetFiles;
import com.ikas.ai.resourcecenter.module.dataset.model.vo.DataSetVO;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetFilesService;
import com.ikas.ai.resourcecenter.module.dataset.service.DataSetService;
import com.ikas.ai.resourcecenter.module.datasource.dao.ClickhouseDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.DefaultSortEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableDefinitionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.datasource.service.DataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.service.PermissionCheckService;
import com.ikas.ai.resourcecenter.module.workgroup.service.ISysWorkGroupUserService;
import com.ikas.ai.resourcecenter.utils.CommonUtil;
import com.ikas.ai.resourcecenter.utils.DataSetUtil;
import com.ikas.dataprovider.enums.DataViewOperatorEnum;
import com.ikas.dataprovider.enums.ScriptTypeEnum;
import com.ikas.dataprovider.enums.ValueTypeEnum;
import com.ikas.dataprovider.manager.DataProviderManager;
import com.ikas.dataprovider.model.*;
import com.ikas.dataprovider.model.sqloperator.FilterOperator;
import com.ikas.dataprovider.script.JoinCondition;
import com.ikas.dataprovider.script.QueryScript;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 15:57
 * @version: V1.0
 */
@Slf4j
@Service
public class DataSetServiceImpl extends ServiceImpl<DataSetDAO, DataSet> implements DataSetService {


    @Value("${spring.clickhouse.datasource.cluster:cluster_ai_model}")
    private String clickhouseCluster;
    @Value("${mete.generate.dataset.prefix:t_mete_dataset_}")
    private String tableNamePrefix;
    @Value("${spring.clickhouse.datasource.database:default}")
    private String databaseName;
    //对应t_data_source中数据源的id
    @Value("${mete.generate.dataset.clickhouse.datasource.name:10000}")
    private Long clickhouseDatasourceId;
    @Value("${datasource.insert.batch.size:3000}")
    private int insertBatchSize;
    @Value("${datax.target.datasource.url:jdbc:clickhouse://192.168.13.31:8123/ai_model_dev}")
    private String dataXTargetDatasourceUrl;
    public static final Integer DATA_VIEW_TOTAL = 10000;


    @Resource
    DataSetFilesService filesService;
    @Resource
    ISysWorkGroupUserService workGroupUserService;
    @Resource
    DataSourceService dataSourceService;
    @Resource
    DataProviderService dataProviderService;
    @Resource
    DataProviderManager dataProviderManager;
    @Resource
    RemoteDataXApiService dataXApiService;
    @Resource
    private PermissionCheckService permissionCheckService;
    @Resource
    private RemoteResourceReferenceClient remoteResourceClient;
    @Resource
    private AuthorizationService authorizationService;

    @Resource
    DataSetDAO dataSetDAO;
    @Resource
    ClickhouseDAO clickhouseDAO;

    // 判定sql是否为多表关联的正则表达式
    private Pattern pattern = Pattern.compile(
            "\\b(inner|left|right|full|cross)?\\s*join\\b.*?\\bon\\b",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );


    @Override
    public List<DataSet> pageQuery(DataSetDTO dto) {
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        PageUtil.configPageHelper(dto.getPage(), dto.getSize(), dto.getOrderBy(), DefaultSortEnum.CREATE_TIME_DESC.sort);
        List<DataSet> list = dataSetDAO.pageQuery(user, dto);
        CommonUtil.datasetCreaterCheck(user, list);
        return list;
    }

    @Override
    public List<DataSet> listSets(DataSetDTO dto) {
        //获取当前登录用户信息
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //获取用户的工作组列表
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        PageUtil.configPageHelper(dto.getPage(), dto.getSize(), dto.getOrderBy(), DefaultSortEnum.CREATE_TIME_DESC.sort);
        List<DataSet> list = dataSetDAO.listDataSetByUser(user, dto, userWorkGroupIds);
        CommonUtil.datasetCreaterCheck(user, list);
        return list;
    }

    @DSTransactional
    @Override
    public DataSet saveDataSet(DataSetSaveDTO dto) {
        DataSetSourceTypeEnum type = dto.getSourceType();
        DataSet dataSet = new DataSet();
        dataSet.setName(dto.getName());
        dataSet.setDescr(StrUtil.isBlank(dto.getDescr()) ? "" : dto.getDescr().trim());
        dataSet.setType(dto.getType());
        dataSet.setTempSql(StrUtil.emptyToDefault(dto.getSuperiorSetting(), ""));
        switch (type) {
            case JDBC:
                saveJDBCDataSet(dataSet, dto);
                break;
//            case API:
//                saveAPIDataSet(dataSet, dto);
//            break;
            case FILE:
                saveFilesDataSet(dataSet, dto);
                break;
        }
        return dataSet;
    }

    @Override
    public DataSetVO findDataSet(Long objId) {
        DataSet dataSet = getById(objId);
        if (Objects.isNull(dataSet)) return null;
        DataSetVO vo = new DataSetVO();
        vo.setName(dataSet.getName());
        vo.setDescr(dataSet.getDescr());
        vo.setVersionNo(dataSet.getVersionNo());
        vo.setType(dataSet.getType());
        vo.setSourceType(dataSet.getSourceType());
        vo.setTempSql(StrUtil.emptyToDefault(dataSet.getTempSql(), ""));
        vo.setQuerySql(dataSet.getQuerySql());
        vo.setId(objId);
        //主数据源id
        vo.setSourceId(dataSet.getSourceId());
        vo.setMainDatabase(dataSet.getMainDatabase());
        DataSetSourceTypeEnum dataSetType = dataSet.getSourceType();
        switch (dataSetType) {
            case JDBC:
                //基本配置解析
                if (StringUtils.isNotBlank(dataSet.getBasicSetting())) {
                    DataSetUtil.parstSetting(dataSet.getBasicSetting(), vo);
                }
                vo.setSuperiorSetting(dataSet.getSuperiorSetting());
                break;
//            case API:
//                DataSetUtil.parstSetting(version.getBasicSetting(), vo);
//                break;
            case FILE:
                List<DataSetFiles> list = filesService.list(new LambdaQueryWrapper<DataSetFiles>()
                        .eq(true, DataSetFiles::getDataSetId, objId));
                list.parallelStream().forEach(file ->{
                    String name = file.getName();
                    file.setName(name.substring(name.lastIndexOf("/") +1));
                });
                vo.setFiles(list);
                break;

        }
        if (StringUtils.isBlank(vo.getMainDataSource())) {
            vo.setMainDataSource(String.valueOf(dataSet.getSourceId()));
        }
        return vo;
    }

    /**
     * 数据集暂存sql
     *
     * @param dto
     * @return
     */
    @Override
    public boolean updateSql(DataSetSaveDTO dto) {
        DataSet dataSet = getById(dto.getId());
        if (dataSet == null) {
            return false;
        }
        if (StringUtils.isBlank(dto.getTempSql())) {
            return false;
        }

        LambdaUpdateWrapper<DataSet> updateWrapper = Wrappers.lambdaUpdate(DataSet.class).set(DataSet::getTempSql, dto.getTempSql())
                .eq(DataSet::getId, dataSet.getId());

        return dataSetDAO.update(null, updateWrapper) > 0;
    }

    @DSTransactional
    @Override
    public DataSet updateDataSet(DataSetSaveDTO dto) {
        DataSet dataSet = getById(dto.getId());
        if (Objects.isNull(dataSet)) return null;
        if (DataSetTypeEnum.archivedSet.equals(dataSet.getType())
                || DataSetTypeEnum.textSet.equals(dataSet.getType())
                || DataSetTypeEnum.offlineSet.equals(dataSet.getType())) {
            JSONObject result = remoteResourceClient.tryDeleteTableName(dataSet.getClusterTableName());
            int code = result.getIntValue(Consts.JSON_RESULT_CODE);
            String msg = result.getString(Consts.JSON_RESULT_MSG);
            if (msg != null) {
                msg = msg.replace("禁止删除", "禁止修改");
            }
            if (code != HttpStatus.OK.value()) {
                log.error("update dataset failure: {}", msg);
                throw new BusinessException(Optional.ofNullable(msg).orElse("修改数据集失败"));
            }
        }
        //文件类型需要修改文件数据
        if (DataSetSourceTypeEnum.isFile(dataSet.getSourceType())) {
            updateFiles(dto);
        }
        if (DataSetSourceTypeEnum.JDBC.equals(dto.getSourceType())) {
            // 先查询数据
            Dataframe dataframe = dataQuery(dto);
            // 如果是多表查询，需要将返回到前端的table_column格式的字段名改回column形式
            // 不然后面再根据BasicSetting去查询时会发现没有table_column这个列名
            if (ObjectUtil.isNotEmpty(dto.getJoinSettings())) {
                dto.getFieldConfigs().forEach(fieldConfig -> {
                    fieldConfig.setField(fieldConfig.getField().replace(fieldConfig.getTable() + "_", ""));
                });
            }
            // 处理字段别名
            handleAlias(dataframe, dto.getFieldConfigs());
            if (ScriptTypeEnum.STRUCT == dto.getTestExecuteParamDTO().getScriptTypeEnum()) {
                dataSet.setQuerySql(getSql(dto));
            } else {
                dataSet.setQuerySql(dataframe.getScript());
            }
            // 如果是当前类型是离线数据集，分两种情况
            // 1.原本是动态数据视图，那么则需要往clickhouse中插入表及数据
            // 2.原本是离线数据集，那么则需要先删除clickhouse中的表，再插入新表及数据
            if (DataSetTypeEnum.offlineSet.equals(dto.getType())) {
                // 本地表名和集群表名
                String localTableName = tableNamePrefix + System.currentTimeMillis();
                String clusterTableName = tableNamePrefix + System.currentTimeMillis() + "_all";
                List<JoinSetting> joinSettings = dto.getJoinSettings();
                String superiorSetting = dto.getSuperiorSetting();
                boolean isSingleTable = true;
                if (ObjectUtil.isNotEmpty(joinSettings) || (superiorSetting != null && pattern.matcher(superiorSetting).find())) {
                    isSingleTable = false;
                }
                if (DataSetTypeEnum.dataView.equals(dataSet.getType())) {
                    // 插入表及数据
                    createTableAndData(dataframe, localTableName, clusterTableName, isSingleTable);
                } else if (DataSetTypeEnum.offlineSet.equals(dataSet.getType())) {
                    // 插入新表及数据
                    createTableAndData(dataframe, localTableName, clusterTableName, isSingleTable);
                    // 删除表
                    deleteChTable(dataSet.getLocalTableName(), dataSet.getClusterTableName());
                }
                dataSet.setLocalTableName(localTableName);
                dataSet.setClusterTableName(clusterTableName);
            } else {
                // 删除表
                deleteChTable(dataSet.getLocalTableName(), dataSet.getClusterTableName());
                dataSet.setLocalTableName(null);
                dataSet.setClusterTableName(null);
            }
        }
        dataSet.setTempSql(StrUtil.emptyToDefault(dto.getSuperiorSetting(), ""));
        dataSet.setName(dto.getName());
        dataSet.setDescr(dto.getDescr());
        dataSet.setType(dto.getType());
        dataSet.setSourceId(dto.getSourceId());
        dataSet.setMainDatabase(dto.getMainDatabase());
        dataSet.setSuperiorSetting(dto.getSuperiorSetting());
        if (!DataSetSourceTypeEnum.isFile(dataSet.getSourceType())) {
            dataSet.setBasicSetting(DataSetUtil.getSettingJson(dto));
        }
        if (dto.getSuperiorSetting() == null) {
            // 如果高级配置为空，则将基础配置字段设置为null
            dataSetDAO.setSuperiorSettingNull(dto.getId());
        } else if (dto.getFieldConfigs() == null) {
            // 如果基础配置为空，则将高级配置字段设置为null
            dataSetDAO.setBasicSettingNull(dto.getId());
        }
        updateById(dataSet);
        return dataSet;
    }

    private void handleAlias(Dataframe dataframe, List<FieldConfig> fieldConfigs) {
        // 处理字段别名问题
        List<Column> columns = dataframe.getColumns();
        if (ObjUtil.isNotNull(fieldConfigs)) {
            fieldConfigs.forEach(fieldConfig -> {
                if (StringUtil.isNotBlank(fieldConfig.getAlias())) {
                    columns.forEach(column -> {
                        if (column.getName().length > 1 && fieldConfig.getTable().equals(column.getName()[0]) && fieldConfig.getField().equals(column.getName()[1])) {
                            column.setName(fieldConfig.getAlias());
                        }
                        // TODO 按理来说此处的逻辑应该是上面那样，但由于现在tdEngine拿不到表名的问题，导致需要特殊处理，后续表名问题解决后可能要改回来
//                        String columnName = "";
//                        if (column.getName().length > 1) {
//                            columnName = column.getName()[1];
//                        } else {
//                            columnName = column.getName()[0];
//                        }
//                        if (fieldConfig.getField().equals(columnName)) {
//                            column.setName(column.getName()[0], fieldConfig.getAlias());
//                        }
                    });
                }
            });
            dataframe.setColumns(columns);
        }
    }

    // 删除clickhouse中的表
    private void deleteChTable(String localTableName, String clusterTableName) {
        if (StrUtil.isNotBlank(localTableName)) {
            clickhouseDAO.dropTable(localTableName, clickhouseCluster);
            clickhouseDAO.dropTable(clusterTableName, clickhouseCluster);
        }
    }

    @DSTransactional
    @Override
    public DataSet deleteDataSet(Long objId) {
        JSONObject jsonObject = remoteResourceClient.tryDeleteDataView(objId);
        int code = jsonObject.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonObject.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("delete dataset failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("删除数据集失败"));
        }
        DataSet dataSet = getById(objId);
        if (Objects.isNull(dataSet)) return null;
        //删除数据集
        removeById(objId);
        //文件类型数据集需要清理文件
        if (DataSetSourceTypeEnum.isFile(dataSet.getSourceType())) {
            filesService.removeDataSetFilesByDataSetId(objId);
        }
        // 检查当前数据集是否正在某流程使用
        if (DataSetTypeEnum.archivedSet.equals(dataSet.getType())
                || DataSetTypeEnum.textSet.equals(dataSet.getType())
                || DataSetTypeEnum.offlineSet.equals(dataSet.getType())) {
            JSONObject result = remoteResourceClient.tryDeleteTableName(dataSet.getClusterTableName());
            int code2 = result.getIntValue(Consts.JSON_RESULT_CODE);
            String msg2 = result.getString(Consts.JSON_RESULT_MSG);

            if (code2 != HttpStatus.OK.value()) {
                log.error("delete dataset failure: {}", msg2);
                throw new BusinessException(Optional.ofNullable(msg2).orElse("删除数据集失败"));
            }
            // 如果是存档数据集或文本数据集，需要判断当前数据集是否还有其他引用，如果没有，则同时删除clickhouse表
            remoteResourceClient.removeReference(dataSet.getClusterTableName());
        }
        if (DataSetTypeEnum.offlineSet.equals(dataSet.getType())) {
            deleteChTable(dataSet.getLocalTableName(), dataSet.getClusterTableName());
        }
        // 清除授权数据
        List<Long> idList = new ArrayList<>();
        idList.add(objId);
        authorizationService.removeAuthByIds(AuthTypeEnum.DATASET, idList);
        return dataSet;
    }

    @Override
    public DataSet useDataSetVersion(Long versionId) {
        return null;
    }

    private void saveJDBCDataSet(DataSet set, DataSetSaveDTO dataSetSaveDTO) {
        set.setSourceType(DataSetSourceTypeEnum.JDBC);
        Dataframe dataframe = dataQuery(dataSetSaveDTO);
        // 1.根据配置信息查询数据
        // 如果是多表查询，需要将返回到前端的table_column格式的字段名改回column形式
        // 不然后面再根据BasicSetting去查询时会发现没有table_column这个列名
        if (ObjectUtil.isNotEmpty(dataSetSaveDTO.getJoinSettings())) {
            dataSetSaveDTO.getFieldConfigs().forEach(fieldConfig -> {
                fieldConfig.setField(fieldConfig.getField().replace(fieldConfig.getTable() + "_", ""));
            });
        }
        // 处理字段别名
        handleAlias(dataframe, dataSetSaveDTO.getFieldConfigs());
        // 2.插入sql，并保存数据集
//            set.setQuerySql(dataframe.getScript());
        // 由于默认是以点.为分隔符，此处的逻辑是将.替换为_，querysql字段
        if (ScriptTypeEnum.STRUCT == dataSetSaveDTO.getTestExecuteParamDTO().getScriptTypeEnum()) {
            set.setQuerySql(getSql(dataSetSaveDTO));
        } else {
            set.setQuerySql(dataframe.getScript());
        }
        // 3.如果是离线数据集将数据插入到clickhouse
        if (DataSetTypeEnum.offlineSet.equals(set.getType())) {
            // 本地表名和集群表名
            String localTableName = tableNamePrefix + System.currentTimeMillis();
            String clusterTableName = tableNamePrefix + System.currentTimeMillis() + "_all";

            while (dataframe.getRows().size() > 0) {
                // 分页查询数据，然后再插入到clickhouse
                List<JoinSetting> joinSettings = dataSetSaveDTO.getJoinSettings();
                String superiorSetting = dataSetSaveDTO.getSuperiorSetting();
                boolean isSingleTable = true;
                if (ObjectUtil.isNotEmpty(joinSettings) || (superiorSetting != null && pattern.matcher(superiorSetting).find())) {
                    isSingleTable = false;
                }
                createTableAndData(dataframe, localTableName, clusterTableName, isSingleTable);
                TestExecuteParamDTO testExecuteParamDTO = dataSetSaveDTO.getTestExecuteParamDTO();
                testExecuteParamDTO.setPage(testExecuteParamDTO.getPage() + 1);
                dataframe = dataQuery(dataSetSaveDTO);
            }
            // 存入表名
            set.setLocalTableName(localTableName);
            set.setClusterTableName(clusterTableName);
        }
        set.setSourceId(dataSetSaveDTO.getSourceId());
        set.setMainDatabase(dataSetSaveDTO.getMainDatabase());
        //基本配置和高级配置为 二选一
        if (StringUtils.isBlank(dataSetSaveDTO.getSuperiorSetting())) {
            set.setBasicSetting(DataSetUtil.getSettingJson(dataSetSaveDTO));
        } else {
            set.setSuperiorSetting(dataSetSaveDTO.getSuperiorSetting());
        }
        save(set);
    }

    private void handleTDEngineOfflineSet(Dataframe dataframe, DataSetSaveDTO dataSetSaveDTO, DataSet set, DataSource dataSource) {
        // 处理字段别名
        handleAlias(dataframe, dataSetSaveDTO.getFieldConfigs());
        // 2.插入sql，并保存数据集
        String script = dataframe.getScript();
        set.setQuerySql(script);
        int limit = script.indexOf("LIMIT");
        // 开始DataX逻辑构建
        // ①构建job.json文件
        // 处理reader端相关配置
        // 将密码解密
        dataProviderService.passwordHandle(dataSource);
        JSONObject config = JSONObject.parseObject(dataSource.getConfig());
        // 处理writer端相关配置
        DataSource writerDatasource = dataSourceService.getById(clickhouseDatasourceId);
        dataProviderService.passwordHandle(writerDatasource);
        JSONObject writerConfig = JSONObject.parseObject(writerDatasource.getConfig());
        writerConfig.put("url", dataXTargetDatasourceUrl);
        // 还需要提前建表
        // 本地表名和集群表名
        String localTableName = tableNamePrefix + System.currentTimeMillis();
        log.info("插入表名：" + localTableName);
        List<JoinSetting> joinSettings = dataSetSaveDTO.getJoinSettings();
        String superiorSetting = dataSetSaveDTO.getSuperiorSetting();
        boolean isSingleTable = true;
        if (ObjectUtil.isNotEmpty(joinSettings) || (superiorSetting != null && pattern.matcher(superiorSetting).find())) {
            isSingleTable = false;
        }
        String primaryKey = createTable2(dataframe.getColumns(), localTableName, isSingleTable);
        // 先构建未分页的查询语句
        if (limit != -1) {
            script = script.substring(0, limit);
        }
        // 然后根据总行数来构建所有的分页sql，一并传给DataX
        Integer total = dataframe.getPageInfo().getTotal();
        List<String> querySqlList = buildQuerySql(script, total);
        String json = DataXJobConfig.buildConfig(config, querySqlList, primaryKey, writerConfig, localTableName).toJSONString();
        String path = Objects.requireNonNull(this.getClass().getClassLoader().getResource("")).getPath() + "job.json";
        log.info(path);
        // ②执行ETL操作
        try {
            Map<String, String> param = new HashMap<>();
            param.put("json", json);
            List<String> execute = dataXApiService.execute(param);
            for (String s : execute) {
                log.info(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
            clickhouseDAO.dropTable(localTableName, clickhouseCluster);
            throw new BusinessException("DataX执行失败");
        }
        // 存入表名
        set.setLocalTableName(localTableName);
        set.setClusterTableName(localTableName);
    }

    private List<String> buildQuerySql(String script, Integer total) {
        List<String> querySqlList = new ArrayList<>();
        int size = 50000;
        if (total <= size) {
            querySqlList.add(script);
        } else {
            int x = total / size + 1;
            for (int i = 0; i < x; i++) {
                StringBuilder sb = new StringBuilder();
                sb.append(script).append(" LIMIT 50000 OFFSET ");
                sb.append(i * size);
                querySqlList.add(sb.toString());
            }
        }
        return querySqlList;
    }

    // 数据查询
    private Dataframe dataQuery(DataSetSaveDTO dataSetSaveDTO) {
        TestExecuteParamDTO param = dataSetSaveDTO.getTestExecuteParamDTO();
        // 1.根据配置信息查询数据
        TestExecuteParamDTO dto = new TestExecuteParamDTO();
        buildExecuteParamDTO(dto, param, dataSetSaveDTO.getSourceId(), param.getDatabaseName(), param.getTableName());
        dto.setScript(DataViewOperatorEnum.replaceCompareCharacter(dto.getScript()));
        //查找实体
        DataSource source = dto.getDataSource();
        if (source == null) {
            Assert.notBlank(dto.getSourceId(), "sourceId必填");
            source = dataSourceService.getById(dto.getSourceId());
        }
        dataProviderService.passwordHandle(source);
        //权限相关
        List<ScriptVariable> variables = dto.getVariables();
        if (!CollectionUtils.isEmpty(variables)) {
            for (ScriptVariable variable : variables) {
                if (variable.isExpression()) {
                    variable.setValueType(ValueTypeEnum.FRAGMENT);
                }
                if (StringUtils.isNotBlank(variable.getDefaultValue())) {
                    List<String> list = JSON.parseArray(variable.getDefaultValue(), String.class);
                    Set<String> values = new HashSet<>(list);
                    variable.setValues(values);
                }
            }
        } else {
            variables = new ArrayList<>();
        }
        QueryScript queryScript = QueryScript.builder()
                .test(dto.isTest())
                .sourceId(String.valueOf(source.getId()))
                .script(dto.getScript())
                .scriptType(dto.getScriptTypeEnum())
                .variables(variables)
                .build();
        DataProviderSource providerSource = dataProviderService.parseDataProviderConfig(source);
        ExecuteParam executeParam = ExecuteParam
                .builder()
                .pageInfo(Page.builder().pageNum(dto.getPageNum()).pageSize(dto.getPageSize()).total(2000000).countTotal(true).build())
                .includeColumns(Collections.singleton(SelectColumn.of(null, "*")))
                .columns(dto.getColumns())
                .filters(dto.getFilters())
                .joinColumns(dto.getJoinColumns())
                .serverAggregate((boolean) providerSource.getProperties().getOrDefault("serverAggregate", false))
                .cacheEnable(false)
                .dbType(source.getSubType())
                .build();
        Dataframe dataframe = null;
        try {
            dataframe = dataProviderManager.execute(providerSource, queryScript, executeParam);
            return dataframe;
        } catch (Exception e) {
            log.error("查询失败，请检查配置是否正确：" + e.getMessage());
            throw new BusinessException("查询失败，请检查配置是否正确");
        }
    }

    // 获取sql
    private String getSql(DataSetSaveDTO dataSetSaveDTO) {
        TestExecuteParamDTO param = dataSetSaveDTO.getTestExecuteParamDTO();
        TestExecuteParamDTO dto = new TestExecuteParamDTO();
        buildExecuteParamDTO(dto, param, dataSetSaveDTO.getSourceId(), param.getDatabaseName(), param.getTableName());
        List<SelectColumn> columns = dto.getColumns();
        columns.forEach(column -> {
            String[] columnNames = column.getColumnNames(false, "");
            if (columnNames.length > 1) {
                if (ObjectUtil.isNotEmpty(dto.getJoinColumns()) || (dto.getScript() != null && pattern.matcher(dto.getScript()).find())) {
                    column.setAlias(columnNames[0] + "_" + columnNames[1]);
                } else {
                    column.setAlias(columnNames[1]);
                }
            }
        });
        List<FieldConfig> fieldConfigs = dataSetSaveDTO.getFieldConfigs();
        if (ObjUtil.isNotNull(fieldConfigs)) {
            fieldConfigs.forEach(fieldConfig -> {
                    if (StringUtil.isNotBlank(fieldConfig.getAlias())) {
                        dto.getColumns().forEach(column -> {
                            String[] columnNames = column.getColumnNames(false, "");
                            if (columnNames.length > 1 && fieldConfig.getTable().equals(columnNames[0]) && fieldConfig.getField().equals(columnNames[1])) {
//                                column.setColumn(fieldConfig.getAlias());
                                column.setAlias(fieldConfig.getAlias());
                            }
                        });
                    }
            });
        }
        dto.setScript(DataViewOperatorEnum.replaceCompareCharacter(dto.getScript()));
        //查找实体
        DataSource source = dto.getDataSource();
        if (source == null) {
            Assert.notBlank(dto.getSourceId(), "sourceId必填");
            source = dataSourceService.getById(dto.getSourceId());
        }
        dataProviderService.passwordHandle(source);
        //权限相关
        List<ScriptVariable> variables = dto.getVariables();
        if (!CollectionUtils.isEmpty(variables)) {
            for (ScriptVariable variable : variables) {
                if (variable.isExpression()) {
                    variable.setValueType(ValueTypeEnum.FRAGMENT);
                }
                if (StringUtils.isNotBlank(variable.getDefaultValue())) {
                    List<String> list = JSON.parseArray(variable.getDefaultValue(), String.class);
                    Set<String> values = new HashSet<>(list);
                    variable.setValues(values);
                }
            }
        } else {
            variables = new ArrayList<>();
        }
        QueryScript queryScript = QueryScript.builder()
                .test(dto.isTest())
                .sourceId(String.valueOf(source.getId()))
                .script(dto.getScript())
                .scriptType(dto.getScriptTypeEnum())
                .variables(variables)
                .build();
        DataProviderSource providerSource = dataProviderService.parseDataProviderConfig(source);
        ExecuteParam executeParam = ExecuteParam
                .builder()
                .pageInfo(Page.builder().pageNum(dto.getPageNum()).pageSize(dto.getPageSize()).countTotal(true).build())
                .includeColumns(Collections.singleton(SelectColumn.of(null, "*")))
                .columns(dto.getColumns())
                .filters(dto.getFilters())
                .joinColumns(dto.getJoinColumns())
                .serverAggregate((boolean) providerSource.getProperties().getOrDefault("serverAggregate", false))
                .cacheEnable(false)
                .dbType(source.getSubType())
                .build();
        try {
            return dataProviderManager.getSql(providerSource, queryScript, executeParam);
        } catch (Exception e) {
            log.error("查询失败，请检查配置是否正确：" + e.getMessage());
            throw new BusinessException("查询失败，请检查配置是否正确");
        }
    }

    // 创建表及插入数据
    private void createTableAndData(Dataframe dataframe, String localTableName, String clusterTableName, Boolean isSingleTable) {
        // 表头
        List<Column> columns = dataframe.getColumns();
        // 表数据
        List<List<Object>> rows = dataframe.getRows();
        if (clickhouseDAO.checkIfExistsTable(clusterTableName) != 1) {
            createTable(columns, localTableName, clusterTableName, isSingleTable);
        }
        // 插入数据
        if (rows.size() > insertBatchSize) {
            // 将数据根据单次插入最大数据量3000来切分
            int x = rows.size() / insertBatchSize;
            List<List<List<Object>>> list = new ArrayList<>();
            for (int i = 0; i <= x; i++) {
                int startIndex = i * insertBatchSize;
                if (startIndex > rows.size()) {
                    break;
                }
                int endIndex = (i + 1) * insertBatchSize;
                if (rows.size() <= endIndex) {
                    endIndex = rows.size();
                }
                List<List<Object>> lists = rows.subList(startIndex, endIndex);
                list.add(lists);
            }
            // id从1开始
            int id = 1;
            for (List<List<Object>> item : list) {
                StringBuilder sb = new StringBuilder();
                for (List<Object> objects : item) {
                    sb.append(rowToInsertVal(id++, objects));
                }
                String values = sb.substring(0, sb.length() - 1);
                insertValues(localTableName, clusterTableName, values);
            }
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < rows.size(); i++) {
                // id从1开始
                sb.append(rowToInsertVal(i + 1, rows.get(i)));
            }
            insertValues(localTableName, clusterTableName, sb.substring(0, sb.length() - 1));
        }
    }

    private void createTable(List<Column> columns, String localTableName, String clusterTableName, Boolean isSingleTable) {
        try {
            TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
            tableDefinitionDTO.setCluster(clickhouseCluster);
            tableDefinitionDTO.setDatabase(databaseName);
            tableDefinitionDTO.setLocalTableName(localTableName);
            tableDefinitionDTO.setClusterTableName(clusterTableName);
            tableDefinitionDTO.addColumnDefine("id_", CHDataTypeEnum.UInt32);
            tableDefinitionDTO.setPrimaryKey("id_");
            tableDefinitionDTO.setOrderBy("id_");
            columns.forEach(item -> {
                String column;
                if (item.getName().length > 1) {
                    // 由于有的类型数据源中item.getName()结构为表名.字段名
                    // 有的结构就只有一个字段名，所以需要做以下判断
                    // 类型为tableName.columnName
                    // 第一种情况
                    // item.getName()[0] = 'table'
                    // item.getName()[1] = 'column'
                    // 第二种情况
                    // item.getName()[0] = 'table'
                    // item.getName()[1] = 'table.column'
                    if (item.getName()[1].contains(item.getName()[0])) {
                        // 但是又需要排除取别名时，也满足下面的contains，所以又需要做以下判断
                        if (item.getName()[1].contains("\\.")) {
                            column = item.getName()[1].split("\\.")[1];
                        } else {
                            column = item.getName()[1];
                        }
                    } else {
                        column = item.getName()[1];
                    }
                    if (!isSingleTable) {
                        column = item.getName()[0] + "_" + column;
                    }
                } else {
                    column = item.getName()[0];
                }
                tableDefinitionDTO.addColumnDefine(column, ClickHouseTypeMappingConfig.typeMapping(item.getType().name()));
            });
            clickhouseDAO.createLocalTable(tableDefinitionDTO);
            clickhouseDAO.createClusterTable(tableDefinitionDTO);
        } catch (Exception e) {
            deleteChTable(localTableName, clusterTableName);
            throw new BusinessException("创建表失败：" + e.getMessage());
        }
    }

    /**
     * 创建本地表
     * @param columns
     * @param localTableName
     * @return
     */
    private String createTable2(List<Column> columns, String localTableName, Boolean isSingleTable) {
        String primaryKey = "";
        try {
            for (Column value : columns) {
                if (ValueTypeEnum.DATE.equals(value.getType()) || ValueTypeEnum.TIMESTAMP.equals(value.getType())) {
                    if (value.getName().length > 1) {
                        primaryKey = value.getName()[1];
                    } else {
                        primaryKey = value.getName()[0];
                    }
                }
            }
            TableDefinitionDTO tableDefinitionDTO = new TableDefinitionDTO();
            tableDefinitionDTO.setCluster(clickhouseCluster);
            tableDefinitionDTO.setDatabase(databaseName);
            tableDefinitionDTO.setLocalTableName(localTableName);
            tableDefinitionDTO.setPrimaryKey(primaryKey);
            tableDefinitionDTO.setOrderBy(primaryKey);
            columns.forEach(item -> {
                String column;
                if (item.getName().length > 1) {
                    // 由于有的类型数据源中item.getName()结构为表名.字段名
                    // 有的结构就只有一个字段名，所以需要做以下判断
                    // 类型为tableName.columnName
                    // 第一种情况
                    // item.getName()[0] = 'table'
                    // item.getName()[1] = 'column'
                    // 第二种情况
                    // item.getName()[0] = 'table'
                    // item.getName()[1] = 'table.column'
                    if (item.getName()[1].contains(item.getName()[0])) {
                        // 但是又需要排除取别名时，也满足下面的contains，所以又需要做以下判断
                        if (item.getName()[1].contains("\\.")) {
                            column = item.getName()[1].split("\\.")[1];
                        } else {
                            column = item.getName()[1];
                        }
                    } else {
                        column = item.getName()[1];
                    }
                    if (!isSingleTable) {
                        column = item.getName()[0] + "_" + column;
                    }
                } else {
                    column = item.getName()[0];
                }
                tableDefinitionDTO.addColumnDefine(column, CHDataTypeEnum.String);
            });
            clickhouseDAO.createLocalTable(tableDefinitionDTO);
        } catch (Exception e) {
            clickhouseDAO.dropTable(localTableName, clickhouseCluster);
            throw new BusinessException("创建表失败：" + e.getMessage());
        }
        return primaryKey;
    }

    private void insertValues(String localTableName, String clusterTableName, String values) {
        try {
            clickhouseDAO.insertValues(clusterTableName, values);
        } catch (Exception e) {
            e.printStackTrace();
            deleteChTable(localTableName, clusterTableName);
            throw new BusinessException("插入表数据失败，报错信息：" + e.getMessage().substring(0, 200) + "...");
        }
    }

    private String rowToInsertVal(Integer id, List<Object> row) {
        StringBuilder sb = new StringBuilder("(");
        sb.append(id).append(",");
        for (int i = 0; i < row.size(); i++) {
            if (i != 0) {
                sb.append(",");
            }
            if (row.get(i) != null) {
                // 对于clickhouse的DateTime类型，从resultSet中取出的默认格式为LocalDateTime，即YYYY-MM-DDTHH:MM
                // 但Clickhouse支持的是YYYY-MM-DD HH:MM:SS，则需要在此处做转换
                if (row.get(i) instanceof LocalDateTime) {
                    String timeStr = LocalDateTimeUtil.formatDateTime((LocalDateTime) row.get(i), LocalDateTimeUtil.DATETIMEFORMATTPL);
                    sb.append("'").append(timeStr).append("'");
                } else if (row.get(i) instanceof Timestamp) {
                    String timeStr = new SimpleDateFormat(LocalDateTimeUtil.DATETIMEFORMATTPL).format((Timestamp) row.get(i));
                    sb.append("'").append(timeStr).append("'");
                } else {
                    sb.append("'").append(row.get(i).toString()).append("'");
                }
            } else {
                sb.append("null");
            }
        }
        sb.append("),");
        return sb.toString();
    }

    //配置查询参数
    private void buildExecuteParamDTO(TestExecuteParamDTO dto, TestExecuteParamDTO param, Long sourceId, String databaseName, String tableName) {
        dto.setSourceId(String.valueOf(sourceId));
        dto.setPageNum(param.getPage());
        dto.setPageSize(param.getPageSize());
        dto.setScriptTypeEnum(param.getScriptTypeEnum());
        dto.setCatalogName(param.getCatalogName());

        DataSource dataSource = dataSourceService.getById(dto.getSourceId());
        if (StrUtil.equalsIgnoreCase(dataSource.getSubType(), "PRESTO")) {
            dto.setCatalogName(dataSource.getCatalog());
        }
        String script;
        if (ScriptTypeEnum.STRUCT == dto.getScriptTypeEnum()) {
            dto.setColumns(param.getColumns());
            dto.setFilters(param.getFilters());
            dto.setJoinColumns(param.getJoinColumns());
            //struct类型的脚本格式
            script = "{\"database\":[\"" + databaseName + "\"],\"table\":[\"" + tableName + "\"],\"columns\":\"all\",\"joins\":[],\"sourceId\":\"" + sourceId + "\"}";
            if (StringUtils.isNotBlank(dto.getCatalogName())) {
                script = String.format("{\"catalog\":[\"%s\"],", dto.getCatalogName()) + script.substring(1);

            }
        } else {
            //sql类型的查询
            script = param.getScript();
        }
//        script = "select * from t_data_source where type='JDBC';";
        dto.setScript(script);
        dto.setVariables(Collections.emptyList());
        dto.setTest(false);
    }

    private void saveAPIDataSet(DataSet set, DataSetSaveDTO dto) {
        set.setSourceType(DataSetSourceTypeEnum.API);
        set.setBasicSetting(DataSetUtil.getSettingJson(dto));
        set.setSourceId(dto.getSourceId());
        save(set);
    }

    private void saveFilesDataSet(DataSet set, DataSetSaveDTO dto) {
        set.setSourceType(DataSetSourceTypeEnum.FILE);
        set.setSourceId(dto.getSourceId());
        save(set);
        List<DataSetFiles> files = dto.getFiles();
        //保存文件信息
        files.forEach(f -> {
            f.setDataSetId(set.getId());
        });
        filesService.copyMinIOFiles(dto.getFiles(), set.getId());
        filesService.saveBatch(dto.getFiles());
    }

    //文件类型数据集 修改文件
    private void updateFiles(DataSetSaveDTO dto) {
        List<DataSetFiles> removeFiles = dto.getRemoveFiles();
        List<DataSetFiles> addFiles = dto.getAddFiles();
        //文件修改
        filesService.removeByIds(removeFiles.stream().map(BaseEntity::getId).collect(Collectors.toList()));
        addFiles.forEach(f -> {
            f.setDataSetId(dto.getId());
        });
        //minIO文件操作
        filesService.removeMinIOFiles(removeFiles);
        filesService.copyMinIOFiles(addFiles, dto.getId());
        filesService.saveBatch(addFiles);

    }

    @Override
    public List<Map<String, Object>> staticDataSetList() {
        //获取当前登录用户信息
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //获取用户的工作组列表
        List<Long> userWorkGroupIds = workGroupUserService.getUserWorkGroupIds(user.getId());
        DataSetDTO dto = new DataSetDTO();
        List<String> typeList = new ArrayList<>();
        typeList.add(DataSetTypeEnum.offlineSet.name());
        typeList.add(DataSetTypeEnum.archivedSet.name());
        typeList.add(DataSetTypeEnum.textSet.name());
        dto.setType(typeList);
        List<DataSet> list = dataSetDAO.listDataSetByUser(user, dto, userWorkGroupIds);
        CommonUtil.datasetCreaterCheck(user, list);
        List<Map<String, Object>> result = new ArrayList<>();
        list.forEach(dataSet -> {
            Long id = dataSet.getId();
            Map<String, Object> map = new HashMap<>();
            map.put("dataSetId", id);
            map.put("name", dataSet.getName());
            map.put("type", dataSet.getType().name());
            map.put("sourceType", dataSet.getSourceType().name());
            map.put("versionNo", dataSet.getVersionNo());
            map.put("descr", dataSet.getDescr());
            map.put("querySql", dataSet.getQuerySql());
            map.put("localTableName", dataSet.getLocalTableName());
            map.put("clusterTableName", dataSet.getClusterTableName());
            map.put("sourceId", dataSet.getSourceId());
            result.add(map);
        });
        return result;
    }

    public void shareDataSet(Map<String, String> params) {
        // 获取表名
        String tableName = params.get("tableName");
        // 获取数据集类型
        String type = params.get("type");
        DataSet dataSet = new DataSet();
        dataSet.setName(params.get("name"));
        if (DataSetTypeEnum.archivedSet.name().equals(type)) {
            dataSet.setType(DataSetTypeEnum.archivedSet);
        } else if (DataSetTypeEnum.textSet.name().equals(type)) {
            dataSet.setType(DataSetTypeEnum.textSet);
        }
        dataSet.setSourceType(DataSetSourceTypeEnum.JDBC);
        dataSet.setClusterTableName(tableName);
        // 添加引用
        remoteResourceClient.addReference(tableName);
        saveDataSetExternalCall(dataSet);
    }

    @Override
    public void saveDataSetExternalCall(DataSet dataSet) {
        // 新增数据集主表
        // 拼接query_sql
        String sql = "SELECT * FROM " + dataSet.getClusterTableName();
        dataSet.setQuerySql(sql);
        dataSet.setSourceId(clickhouseDatasourceId);
        dataSet.setMainDatabase(databaseName);
        dataSet.setSuperiorSetting(sql);
        save(dataSet);
    }

    @Override
    public Dataframe dataView(Long dataSetId, Integer page, Integer pageSize) {
        //检查是否有权限查看数据
//        Boolean permission = permissionCheckService.checkPermission(dataSetId, AuthTypeEnum.DATASET);
//        Assert.isTrue(permission, ()-> new BusinessException("您无权查看"));

        DataSet dataSet = getById(dataSetId);
        String clusterTableName = dataSet.getClusterTableName();
        if (StringUtil.isNotBlank(clusterTableName)
                && (
                DataSetTypeEnum.offlineSet.equals(dataSet.getType())
                        || DataSetTypeEnum.archivedSet.equals(dataSet.getType())
                        || DataSetTypeEnum.textSet.equals(dataSet.getType())
        )
        ) {
            // 离线数据集
            TestExecuteParamDTO param = new TestExecuteParamDTO();
            param.setDatabaseName(databaseName);
            param.setPage(page);
            param.setScriptTypeEnum(ScriptTypeEnum.STRUCT);
            param.setPageSize(pageSize);
            param.setSourceId(clickhouseDatasourceId.toString());
            param.setTableName(clusterTableName);
            TestExecuteParamDTO dto = new TestExecuteParamDTO();
            dto.setDataTotal(DATA_VIEW_TOTAL);
            buildExecuteParamDTO(dto, param, clickhouseDatasourceId, param.getDatabaseName(), param.getTableName());
            Dataframe dataframe = null;
            try {
                dataframe = dataProviderService.testExecute(dto);
            } catch (Exception e) {
                e.printStackTrace();
                throw new BusinessException("查询失败");
            }
            return dataframe;
        } else if (DataSetTypeEnum.dataView.equals(dataSet.getType())) {
            // 动态数据视图
            TestExecuteParamDTO param = new TestExecuteParamDTO();
            param.setDatabaseName(dataSet.getMainDatabase());
            param.setPage(page);
            param.setPageSize(pageSize);
            param.setSourceId(dataSet.getSourceId().toString());
            // 分为两种情况：
            if (StringUtil.isNotBlank(dataSet.getBasicSetting())) {
                // 1.快速配置
                param.setScriptTypeEnum(ScriptTypeEnum.STRUCT);
                JSONObject obj = JSONObject.parseObject(dataSet.getBasicSetting());
                String mainTable = obj.get(DataSetUtil.MAIN_TABLE).toString();
                JSONArray jsonArray = JSONArray.parseArray(obj.get(DataSetUtil.FIELD_CONFIGS).toString());
                List<FieldConfig> fieldConfigs = JSONObject.parseArray(jsonArray.toJSONString(), FieldConfig.class);
                // 构建columns
                List<SelectColumn> columns = new ArrayList<>();
                // 构建filters
                List<FilterOperator> filters = new ArrayList<>();
                fieldConfigs.forEach(config -> {
                    SelectColumn selectColumn = new SelectColumn();
                    String field = config.getField();
                    selectColumn.setAlias(field);
                    String[] split = field.split("\\.");
                    if (split.length > 1) {
                        selectColumn.setColumn(split[0], split[1]);
                    } else {
                        selectColumn.setColumn(config.getTable(), split[0]);
                    }
                    columns.add(selectColumn);
                    // 构建过滤条件
                    if (StringUtil.isNotBlank(config.getOperator())
                            && StringUtil.isNotBlank(config.getValue().toString())) {
                        FilterOperator filterOperator = new FilterOperator();
                        if (split.length > 1) {
                            filterOperator.setColumn(split[0], split[1]);
                        } else {
                            filterOperator.setColumn(config.getTable(), split[0]);
                        }
                        filterOperator.setSqlOperator(FilterOperator.SqlOperator.valueOf(config.getOperator()));
                        SingleTypedValue singleTypedValue = new SingleTypedValue();
                        singleTypedValue.setValue(config.getValue());
                        singleTypedValue.setValueType(ValueTypeEnum.valueOf(config.getValueType()));
                        SingleTypedValue[] values = {singleTypedValue};
                        filterOperator.setValues(values);
                        filters.add(filterOperator);
                    }
                });
                param.setColumns(columns);
                param.setTableName(mainTable);
                param.setFilters(filters);
                // 构建joinColumns
                List<JoinColumn> joinColumns = new ArrayList<>();
                JSONArray joinSettings = obj.getJSONArray(DataSetUtil.JOIN_SETTINGS);
                joinSettings.forEach(o -> {
                    JSONObject joinSetting = (JSONObject) o;
                    JoinColumn joinColumn = new JoinColumn();
                    joinColumn.setJoinType(JoinColumn.JoinType.valueOf(joinSetting.getString(DataSetUtil.JOIN_TYPE)));
                    List<JoinCondition> joinConditions = JSONObject.parseArray(joinSetting.getString(DataSetUtil.JOIN_CONDITIONS), JoinCondition.class);
                    // 在joinConditions中提取关联表表名
                    JoinCondition joinCondition = joinConditions.get(0);
                    String joinTableName = joinCondition.getRight()[0];
                    joinColumn.setJoinTable(joinTableName);
                    joinColumn.setJoinDatabase(joinSetting.getString(DataSetUtil.RIGHT_TABLE_DATABASE));
                    String[] table = {joinSetting.getString(DataSetUtil.RIGHT_TABLE_DATABASE), joinTableName};
                    joinColumn.setTable(table);
                    List<JoinColumn.JoinCondition> joinConditionList = new ArrayList<>();
                    joinConditions.forEach(item -> {
                        JoinColumn.JoinCondition condition = new com.ikas.dataprovider.model.JoinColumn.JoinCondition();
                        condition.setLeft(item.getLeft());
                        condition.setRight(item.getRight());
                        joinConditionList.add(condition);
                    });
                    joinColumn.setJoinConditions(joinConditionList);
                    joinColumns.add(joinColumn);
                });
                param.setJoinColumns(joinColumns);
                TestExecuteParamDTO dto = new TestExecuteParamDTO();
                buildExecuteParamDTO(dto, param, dataSet.getSourceId(), param.getDatabaseName(), param.getTableName());
                Dataframe dataframe = null;
                try {
                    dataframe = dataProviderService.testExecute(dto);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new BusinessException("查询失败");
                }
                handleAlias(dataframe, fieldConfigs);
                return dataframe;
            } else if (StringUtil.isNotBlank(dataSet.getSuperiorSetting())) {
                // 2.sql配置
                param.setScriptTypeEnum(ScriptTypeEnum.SQL);
                param.setScript(dataSet.getSuperiorSetting());
                TestExecuteParamDTO dto = new TestExecuteParamDTO();
                buildExecuteParamDTO(dto, param, dataSet.getSourceId(), param.getDatabaseName(), null);
                Dataframe dataframe = null;
                try {
                    dataframe = dataProviderService.testExecute(dto);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new BusinessException("查询失败");
                }
                return dataframe;
            }
        }
        return null;
    }

    @Override
    public DataSet dsGenerateDataset(Long datasourceId, DataSetSaveDTO dto) {
        DataSource datasource = dataSourceService.getById(datasourceId);
        JSONObject config = JSONObject.parseObject(datasource.getConfig());
        if (config.containsKey("clusterTableName")) {
            // 说明当前数据源写入了数据库
            // 1.不管是文件还是目录类型，都直接将表复制一次就行，所以只需要拿到表名，然后查出数据
            String clusterTableName = config.getString("clusterTableName");
            String sql = "SELECT * FROM " + clusterTableName;
            TestExecuteParamDTO param = new TestExecuteParamDTO();
            param.setDatabaseName(databaseName);
            param.setPageNum(1);
            param.setPageSize(insertBatchSize);
            param.setSourceId(clickhouseDatasourceId.toString());
            param.setScriptTypeEnum(ScriptTypeEnum.SQL);
            param.setScript(sql);
            TestExecuteParamDTO executeParamDTO = new TestExecuteParamDTO();
            buildExecuteParamDTO(executeParamDTO, param, clickhouseDatasourceId, param.getDatabaseName(), null);
            Dataframe dataframe = null;
            // 2.将查出数据插入到新的表中
            String newLocalTableName = tableNamePrefix + System.currentTimeMillis();
            String newClusterTableName = tableNamePrefix + System.currentTimeMillis() + "_all";
            try {
                dataframe = dataProviderService.testExecute(executeParamDTO);
                while (dataframe.getRows().size() > 0) {
                    createTableAndData(dataframe, newLocalTableName, newClusterTableName, false);
                    executeParamDTO.setPageNum(executeParamDTO.getPageNum() + 1);
                    dataframe = dataProviderService.testExecute(executeParamDTO);
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new BusinessException("查询失败");
            }
            // 3.新增数据集
            DataSet dataSet = new DataSet();
            dataSet.setName(dto.getName());
            dataSet.setDescr(StrUtil.isBlank(dto.getDescr()) ? "" : dto.getDescr().trim());
            dataSet.setSourceType(DataSetSourceTypeEnum.JDBC);
            dataSet.setType(DataSetTypeEnum.archivedSet);
            dataSet.setClusterTableName(newClusterTableName);
            saveDataSetExternalCall(dataSet);
            return dataSet;
        } else {
            return saveDataSet(dto);
        }
    }

    @Override
    public List<JSONObject> tableData(Long dataSetId, Integer page, Integer pageSize, String includes) {
        Dataframe dataframe = dataViewForVisual(dataSetId, page, pageSize, Arrays.asList(includes.split(",")));

        List<String> columnList = dataframe.getColumns().stream().map(c -> {
            if (c.getName().length > 1) {
                return c.getName()[1];
            } else {
                return c.getName()[0];
            }
        }).collect(Collectors.toList());
        List<List<Object>> data = dataframe.getRows();

        List<JSONObject> result = Lists.newArrayList();
        for (int i = 0; i < data.size(); i++) {
            List<Object> columnData = data.get(i);
            JSONObject jsonObject = new JSONObject();
            for (int j = 0; j < columnData.size(); j++) {
                jsonObject.put(columnList.get(j), columnData.get(j));
            }
            result.add(jsonObject);
        }
        return result;
    }

    @Override
    public Map<String, List<Object>> tableDataList(Long dataSetId, Integer page, Integer pageSize, String includes) {
        Dataframe dataframe = dataViewForVisual(dataSetId, page, pageSize, Arrays.asList(includes.split(",")));

        List<String> columnList = dataframe.getColumns().stream().map(c -> {
            if (c.getName().length > 1) {
                return c.getName()[1];
            } else {
                return c.getName()[0];
            }
        }).collect(Collectors.toList());
        List<List<Object>> data = dataframe.getRows();

        Map<String, List<Object>> result = Maps.newHashMap();
        for (int i = 0; i < data.size(); i++) {
            List<Object> columnData = data.get(i);
            for (int j = 0; j < columnData.size(); j++) {
                String column = columnList.get(j);
                List<Object> list = result.get(column);
                if (CollectionUtils.isEmpty(list)) {
                    list = Lists.newArrayList();
                    result.put(column, list);
                }
                list.add(columnData.get(j));
            }
        }
        return result;
    }

    @Override
    public Map<Object, Double> tableDataGroup(Long dataSetId, Integer page, Integer pageSize, String includes) {
        final String[] fields = includes.split(","); // split[0] 维度，split[1] 度量，
        Dataframe dataframe = dataViewForVisual(dataSetId, page, pageSize, Arrays.asList(fields));

        final String OTHER = "other";
        if (fields.length != 2) {
            throw new BusinessException("需要选择维度和度量！");
        }

        List<List<Object>> data = dataframe.getRows();
        HashMap<Object, Double> result = Maps.newHashMap();
        for (int i = 0; i < data.size(); i++) {
            List<Object> columnData = data.get(i);
            if (columnData.size() != 2 && Objects.isNull(columnData.get(0))) {
                continue;
            }
            Object dimension = columnData.get(0); // 维度
            Double columnDataValue;
            try {
                columnDataValue = Double.parseDouble(columnData.get(1).toString());
            } catch (Exception e) {
                throw new BusinessException("度量字段必须是数值型");
            }

            Double oldValue = result.get(dimension) == null ? 0d : result.get(dimension);
            result.put(dimension, oldValue + columnDataValue);
        }
        Map<Object, Double> filterMap = result.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).limit(9).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        MapDifference<Object, Double> difference = Maps.difference(result, filterMap);
        Map<Object, Double> otherMap = difference.entriesOnlyOnLeft();
        double otherSum = otherMap.values().stream().mapToDouble(Double::valueOf).sum();
        filterMap.put(OTHER, otherSum);
        return filterMap;
    }

    @Override
    public JSONObject getByClusterTableName(String clusterTableName) {
        DataSet one = lambdaQuery().eq(DataSet::getClusterTableName, clusterTableName).one();
        JSONObject result = new JSONObject();
        if (one != null) {
            result.put("id", one.getId());
            result.put("name", one.getName());
            result.put("tableName", one.getClusterTableName());
            if (DataSetTypeEnum.textSet.equals(one.getType())) {
                result.put("type", 0);
            } else if (DataSetTypeEnum.offlineSet.equals(one.getType())){
                result.put("type", 1);
            } else if (DataSetTypeEnum.archivedSet.equals(one.getType())) {
                result.put("type", 2);
            }
            return result;
        }
        return null;
    }

    private Dataframe dataViewForVisual(Long dataSetId, Integer page, Integer pageSize, List<String> includes) {
        DataSet dataSet = getById(dataSetId);
        String clusterTableName = dataSet.getClusterTableName();

        if (dataSet.getType() != DataSetTypeEnum.dataView && dataSet.getType() != DataSetTypeEnum.offlineSet && dataSet.getType() != DataSetTypeEnum.archivedSet) {
            throw new BusinessException("只支持数据视图、离线数据集、存档数据集");
        }

        if (dataSet.getType() == DataSetTypeEnum.offlineSet || dataSet.getType() == DataSetTypeEnum.archivedSet) {
            // 离线数据集
            TestExecuteParamDTO param = new TestExecuteParamDTO();
            param.setDatabaseName(databaseName);
            param.setPage(page);
            param.setScriptTypeEnum(ScriptTypeEnum.STRUCT);
            param.setSourceId(clickhouseDatasourceId.toString());
            param.setPageSize(pageSize);
            param.setTableName(clusterTableName);
            List<SelectColumn> columns = includes.stream().map(column -> SelectColumn.of(null, new String[]{clusterTableName, column})).collect(Collectors.toList());
            param.setColumns(columns);
            TestExecuteParamDTO dto = new TestExecuteParamDTO();

            buildExecuteParamDTO(dto, param, clickhouseDatasourceId, param.getDatabaseName(), param.getTableName());
            Dataframe dataframe = null;
            try {
                dataframe = dataProviderService.testExecute(dto);
            } catch (Exception e) {
                log.error("查询失败", e);
                throw new BusinessException("查询失败");
            }
            if (Objects.isNull(dataframe)) {
                throw new BusinessException("查询失败, 无法获取有效数据");
            }
            return dataframe;
        } else {
            // 动态数据视图
            Dataframe dataframe = dataView(dataSetId, page, pageSize);
            if (Objects.isNull(dataframe)) {
                throw new BusinessException("查询失败, 无法获取有效数据");
            }
            List<Column> columns = dataframe.getColumns();
            List<Column> filterColumns = Lists.newArrayList();
            List<List<Object>> rows = dataframe.getRows();
            List<List<Object>> filterRows = Lists.newArrayList();

            for (int i = 0; i < rows.size(); i++) {
                List<Object> row = rows.get(i);
                List<Object> filterRow = Lists.newArrayList();
                for (int j = 0; j < columns.size(); j++) {
                    String columnName;
                    if (columns.get(j).getName().length > 1) {
                        columnName = columns.get(j).getName()[1];
                    } else {
                        columnName = columns.get(j).getName()[0];
                    }
                    if (includes.contains(columnName)) {
                        filterRow.add(row.get(j));
                        if (i == 0) {
                            // 只处理一行即可
                            filterColumns.add(columns.get(j));
                        }
                    }
                }
                filterRows.add(filterRow);
            }
            dataframe.setColumns(filterColumns);
            dataframe.setRows(filterRows);
            return dataframe;
        }
    }
}
