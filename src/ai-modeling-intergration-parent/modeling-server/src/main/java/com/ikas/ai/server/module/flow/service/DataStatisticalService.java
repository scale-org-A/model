package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.dataprovider.enums.ScriptType;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.dataprovider.model.sql.AggregateOperator;
import com.ikas.ai.common.dataprovider.model.sql.GroupByOperator;
import com.ikas.ai.common.feign.RemoteResourceClient;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.AsyncUtil;
import com.ikas.ai.common.utils.NumUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.config.clickhouse.ClickHouseProperties;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.dao.DataSetDAO;
import com.ikas.ai.server.module.data.dao.DataSetReferenceDao;
import com.ikas.ai.server.module.data.dao.DataSetStoreDAO;
import com.ikas.ai.server.module.data.dto.TableDefinitionDTO;
import com.ikas.ai.server.module.data.entity.DataSet;
import com.ikas.ai.server.module.data.entity.DataSetReference;
import com.ikas.ai.server.module.data.entity.DataSetStore;
import com.ikas.ai.server.module.data.entity.DatasourceConfig;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSetStatusEnum;
import com.ikas.ai.server.module.data.enums.DataSetTypeEnum;
import com.ikas.ai.server.module.data.enums.DataSourceTypeEnum;
import com.ikas.ai.server.module.data.service.ClickHouseImportService;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.data.service.DataSetService;
import com.ikas.ai.server.module.data.service.ploy.DsPloy;
import com.ikas.ai.server.module.data.service.ploy.DsPloyFactory;
import com.ikas.ai.server.module.data.service.ploy.OtherDataSourcePloy;
import com.ikas.ai.server.module.dataprovider.service.impl.JdbcDataProviderService;
import com.ikas.ai.server.module.dataprovider.service.impl.ProviderManagerService;
import com.ikas.ai.server.module.flow.dto.PieChartDTO;
import com.ikas.ai.server.module.flow.dto.PieChartSourceDTO;
import com.ikas.ai.server.module.flow.enums.HandleType;
import com.ikas.ai.server.module.flow.model.DataSourceObject;
import com.ikas.ai.server.module.flow.model.ReSaveParam;
import com.ikas.ai.server.module.flow.utils.Application;
import com.ikas.ai.server.module.flow.utils.LongParseUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.LRUMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings("all")
public class DataStatisticalService {

    private final Map<String, Dataframe> TEMP_RESULT = new LRUMap<>(100);

    @Value("${spring.clickhouse.datasource.cluster}")
    private String clustName;
    @Value("${spring.clickhouse.datasource.database}")
    private String dbName;
    @Value("${mete.generate.dataset.clickhouse.datasource.name:10000}")
    private Long clickhouseDatasourceId;
    @Resource
    private ClickHouseProperties clickHouseProperties;

    @Resource
    private DataSetService dataSetService;
    @Resource
    private ClickHouseService clickHouseService;
    @Resource
    private ProviderManagerService providerManagerService;
    @Resource
    private DataSetDAO dataSetDao;
    @Resource
    private DataSetStoreDAO dataSetStoreDao;
    @Resource
    private DataSetReferenceDao referenceDao;
    @Resource
    private DsPloyFactory dsPloyFactory;
    @Resource
    private ClickHouseImportService clickHouseImportService;
    @Resource
    private RemoteResourceClient resourceClient;


    /**
     * 获取x轴数据
     * @param tableName
     * @return
     */
    public List<Column> xColumns(String tableName) throws Exception{
        List<Column> list = listColum(dbName, tableName);
        return list;
    }

    /**
     * 获取y轴数据
     * @param tableName
     * @return
     */
    public List<Column> yColumns(String tableName) throws Exception{
        List<Column> list = listColum(dbName, tableName);
        List<Column> columnList = list.stream().filter(item -> item.getType().equals(ValueType.NUMERIC)).collect(Collectors.toList());
        return columnList;
    }

    /**
     * 获取数据表字段集合，同时兼容远程数据源情况
     * @param dbName
     * @param tableName
     * @return
     */
    private List<Column> listColum(String dbName, String tableName) throws Exception{
        //适配远程数据源，此时tableName实际是数据集ID
        if(NumUtil.isNumeric(tableName)){
            List<Column> columns = listColumOnSource(Long.parseLong(tableName));
            return columns;
        } else {
            String tbName = dbName.join(".", tableName);
            List<Column> columns = providerManagerService.readCKTableColumns(tbName);
            return columns;
        }
    }

    /**
     * 获取远程数据源表字段信息
     * @param dataSetId 数据集id
     * @return
     */
    private List<Column> listColumOnSource(Long dataSetId) throws Exception{
        JSONObject jsonObject = dataSetService.selectDataSource(dataSetId);
        if(jsonObject == null || jsonObject.isEmpty()){
            return Collections.emptyList();
        }
        DataProviderSource dataProviderSource = jsonObject.toJavaObject(DataProviderSource.class);
        dataProviderSource.setSourceId("Q" + dataSetId);
        String sql = jsonObject.getString("query_sql");

        JSONObject config = jsonObject.getJSONObject("config");
        Map<String, Object> properties = config.toJavaObject(Map.class);
        if (!CollectionUtils.isEmpty(properties)) {
            for (String key : properties.keySet()) {
                Object val = properties.get(key);
                if (key.equals(JdbcDataProviderService.PASSWORD)) {
                    OtherDataSourcePloy dataSourcePloy = Application.getBean(OtherDataSourcePloy.class);
                    properties.put(key, dataSourcePloy.decryptValue(val.toString()));
                }
            }
        }
        dataProviderSource.setProperties(properties);

        QueryScript queryScript = QueryScript.builder()
                .test(true)
                .sourceId(dataSetId)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(providerManagerService.parseSchema(null))
                .build();
        PageInfo pageInfo = PageInfo.builder().pageNum(1).pageSize(10).total(100).build();
        ExecuteParam queryParam = ExecuteParam.builder().pageInfo(pageInfo).build();
        Dataframe dataframe = executeOnSource(dataProviderSource, queryScript, queryParam);
        return dataframe != null ? dataframe.getColumns() : new ArrayList<>();
    }

    /**
     * 图表统计执行方法
     * @param viewExecuteParam
     * @return
     */
    public Dataframe execute(ViewExecuteParam viewExecuteParam) throws Exception{
        if (viewExecuteParam.isEmpty()) {
            return Dataframe.empty();
        }
        String sql = "select * from " + dbName.join(".", viewExecuteParam.getTable());
        QueryScript queryScript = QueryScript.builder()
                .test(false)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(providerManagerService.parseSchema(null))
                .build();

        if (viewExecuteParam.getPageInfo().getPageNum() < 1) {
            viewExecuteParam.getPageInfo().setPageNum(1);
        }
        Set<SelectColumn> columns = Collections.singleton(SelectColumn.of(null, "*"));
        viewExecuteParam.getPageInfo().setPageSize(Math.min(viewExecuteParam.getPageInfo().getPageSize(), Integer.MAX_VALUE));
        ExecuteParam queryParam = ExecuteParam.builder()
                .columns(viewExecuteParam.getColumns())
                .keywords(viewExecuteParam.getKeywords())
                .functionColumns(viewExecuteParam.getFunctionColumns())
                .aggregators(viewExecuteParam.getAggregators())
                .filters(viewExecuteParam.getFilters())
                .groups(viewExecuteParam.getGroups())
                .orders(viewExecuteParam.getOrders())
                .pageInfo(viewExecuteParam.getPageInfo())
                .includeColumns(columns)
                .concurrencyOptimize(true)
                .serverAggregate(false)
                .cacheEnable(viewExecuteParam.isCache())
                .cacheExpires(viewExecuteParam.getCacheExpires())
                .build();

        Dataframe dataframe = providerManagerService.executeOnLocal(queryScript, queryParam);

        if (!viewExecuteParam.isScript()) {
            dataframe.setScript(null);
        }
        return dataframe;
    }


    /**
     * 饼图接口
     * @param pieChartDTO
     * @return
     */
    public List<Map<String, Object>> pieChart(PieChartDTO pieChartDTO) throws Exception{
        if (pieChartDTO == null) {
            return null;
        }
        String sql = "select * from " + dbName.join(".", pieChartDTO.getTable());
        QueryScript queryScript = QueryScript.builder()
                .test(false)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(providerManagerService.parseSchema(null))
                .build();

        if (pieChartDTO.getPageInfo().getPageNum() < 1) {
            pieChartDTO.getPageInfo().setPageNum(1);
        }

        ViewExecuteParam viewExecuteParam = new ViewExecuteParam();
        ExecuteParam queryParam = handleExecuteParam(viewExecuteParam, pieChartDTO.getPageInfo(), pieChartDTO.getClassifyColumn(), pieChartDTO.getStatisticsColumn());

        Dataframe dataframe = providerManagerService.executeOnLocal(queryScript, queryParam);

        if (!viewExecuteParam.isScript()) {
            dataframe.setScript(null);
        }

        Integer percentType = pieChartDTO.getPercentType();
        List<List<Object>> rows = dataframe.getRows();
        return handleDataFrame(rows, percentType, pieChartDTO.getStatisticsColumn());
    }

    //执行远程数据源
    private Dataframe executeOnSource(DataProviderSource dataProviderSource, QueryScript queryScript, ExecuteParam queryParam) throws Exception{
        Dataframe dataframe = providerManagerService.executeOnSource(dataProviderSource, queryScript, queryParam);
        //对返回字段格式进行处理
        if(dataframe != null){
            List<Column> columnList = dataframe.getColumns().stream().map(item -> {
                String[] itemName = item.getName();
                String str = itemName[0];
                if(str.indexOf(".")!=-1){
                    String s1 = str.substring(0, str.indexOf("."));
                    String s2  = str.substring(str.indexOf(".") + 1);
                    String[] result = new String[]{s1,s2};
                    item.setName(result);
                }
                return item;
            }).collect(Collectors.toList());
            dataframe.setColumns(columnList);
        }
        return dataframe;
    }

    /**
     * 远程数据源执行统计方法
     * @param viewExecuteParam
     * @return
     */
    public Dataframe executeSource(ViewExecuteSourceParam viewExecuteParam) throws Exception{
        JSONObject jsonObject = dataSetService.selectDataSource(viewExecuteParam.getDataSetId());
        if(jsonObject == null || jsonObject.isEmpty()){
            throw new BusinessException("查无信息");
        }
        Long dataSetId = viewExecuteParam.getDataSetId();
        DataProviderSource dataProviderSource = jsonObject.toJavaObject(DataProviderSource.class);
        dataProviderSource.setSourceId("Q" + dataSetId);
        //String databaseName = jsonObject.getString("main_database");
        String sql = jsonObject.getString("query_sql");

        JSONObject config = jsonObject.getJSONObject("config");
        Map<String, Object> properties = config.toJavaObject(Map.class);
        if (!CollectionUtils.isEmpty(properties)) {
            for (String key : properties.keySet()) {
                Object val = properties.get(key);
                if (key.equals(JdbcDataProviderService.PASSWORD)) {
                    OtherDataSourcePloy dataSourcePloy = Application.getBean(OtherDataSourcePloy.class);
                    properties.put(key, dataSourcePloy.decryptValue(val.toString()));
                }
            }
        }
        dataProviderSource.setProperties(properties);

        QueryScript queryScript = QueryScript.builder()
                .test(false)
                .sourceId(dataSetId)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(providerManagerService.parseSchema(null))
                .build();

        if (viewExecuteParam.getPageInfo().getPageNum() < 1) {
            viewExecuteParam.getPageInfo().setPageNum(1);
        }

        viewExecuteParam.getPageInfo().setPageSize(Math.min(viewExecuteParam.getPageInfo().getPageSize(), Integer.MAX_VALUE));
        viewExecuteParam.getPageInfo().setTotal(Integer.MAX_VALUE);

        Set<SelectColumn> columns = Collections.singleton(SelectColumn.of(null, "*"));
        ExecuteParam queryParam = ExecuteParam.builder()
                .columns(viewExecuteParam.getColumns())
                .keywords(viewExecuteParam.getKeywords())
                .functionColumns(viewExecuteParam.getFunctionColumns())
                .aggregators(viewExecuteParam.getAggregators())
                .filters(viewExecuteParam.getFilters())
                .groups(viewExecuteParam.getGroups())
                .orders(viewExecuteParam.getOrders())
                .pageInfo(viewExecuteParam.getPageInfo())
                .includeColumns(columns)
                .concurrencyOptimize(true)
                .serverAggregate(false)
                .cacheEnable(viewExecuteParam.isCache())
                .cacheExpires(viewExecuteParam.getCacheExpires())
                .build();
        Dataframe dataframe = executeOnSource(dataProviderSource, queryScript, queryParam);

        return dataframe;
    }

    public List<Map<String, Object>> pieChartSource(PieChartSourceDTO pieChartSourceDTO) throws Exception {
        Long dataSetId = pieChartSourceDTO.getDataSetId();
        JSONObject jsonObject = dataSetService.selectDataSource(dataSetId);
        if(jsonObject == null || jsonObject.isEmpty()){
            throw new BusinessException("查无信息");
        }
        DataProviderSource dataProviderSource = jsonObject.toJavaObject(DataProviderSource.class);
        dataProviderSource.setSourceId("Q" + dataSetId);
        //String databaseName = jsonObject.getString("main_database");
        String sql = jsonObject.getString("query_sql");

        JSONObject config = jsonObject.getJSONObject("config");
        Map<String, Object> properties = config.toJavaObject(Map.class);
        if (!CollectionUtils.isEmpty(properties)) {
            for (String key : properties.keySet()) {
                Object val = properties.get(key);
                if (key.equals(JdbcDataProviderService.PASSWORD)) {
                    OtherDataSourcePloy dataSourcePloy = Application.getBean(OtherDataSourcePloy.class);
                    properties.put(key, dataSourcePloy.decryptValue(val.toString()));
                }
            }
        }
        dataProviderSource.setProperties(properties);

        QueryScript queryScript = QueryScript.builder()
                .test(false)
                .sourceId(dataSetId)
                .script(sql)
                .scriptType(ScriptType.SQL)
                .variables(new ArrayList<>())
                .schema(providerManagerService.parseSchema(null))
                .build();


        if (pieChartSourceDTO.getPageInfo().getPageNum() < 1) {
            pieChartSourceDTO.getPageInfo().setPageNum(1);
        }
        ViewExecuteParam viewExecuteParam = new ViewExecuteParam();
        ExecuteParam queryParam = handleExecuteParam(viewExecuteParam, pieChartSourceDTO.getPageInfo(), pieChartSourceDTO.getClassifyColumn(), pieChartSourceDTO.getStatisticsColumn());

        Dataframe dataframe = executeOnSource(dataProviderSource, queryScript, queryParam);

        Integer percentType = pieChartSourceDTO.getPercentType();
        List<List<Object>> rows = dataframe.getRows();
        return handleDataFrame(rows, percentType, pieChartSourceDTO.getStatisticsColumn());
    }

    private List<Map<String, Object>> handleDataFrame(List<List<Object>> rows, Integer percentType, String statisticsColumn) {
        if (percentType == 0) {
            rows.sort(createComparator(1));
        } else if (percentType == 1) {
            rows.sort(createComparator(2));
        }
        List<Map<String, Object>> list = new ArrayList<>();
        // 如果大于10，则需要将超出10的部分数据设置为"其他"
        BigDecimal otherCount = new BigDecimal(0);
        BigDecimal otherTotal = new BigDecimal(0);
        for (int i = 0; i < rows.size(); i++) {
            List<Object> row = (List) rows.get(i);
            if (i < 9) {
                Map<String, Object> map = new HashMap<>();
                map.put("name", row.get(0));
                map.put("count", row.get(1));
                if (ObjectUtil.isNotEmpty(statisticsColumn)) {
                    map.put("total", row.get(2));
                }
                list.add(map);
            } else {
                otherCount = otherCount.add(new BigDecimal(row.get(1).toString()));
                if (ObjectUtil.isNotEmpty(statisticsColumn)) {
                    otherTotal = otherTotal.add(new BigDecimal(row.get(2).toString()));
                }
            }
        }
        if (rows.size() > 9) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", "其他");
            map.put("count", otherCount);
            if (ObjectUtil.isNotEmpty(statisticsColumn)) {
                map.put("total", otherTotal);
            }
            list.add(map);
        }
        return list;
    }

    // 动态创建比较器：指定索引位置
    private static Comparator<List<?>> createComparator(int targetIndex) {
        return Comparator.comparing(list -> convertToBigDecimal(list, targetIndex));
    }

    // 将任意索引位置的元素统一转换为 BigDecimal
    private static BigDecimal convertToBigDecimal(List<?> list, int index) {
        Object element = list.get(index);
        if (element instanceof BigDecimal) {
            return (BigDecimal) element;
        } else if (element instanceof Number) {
            return BigDecimal.valueOf(((Number) element).doubleValue());
        } else {
            throw new IllegalArgumentException("统计字段必须是数字类型");
        }
    }


    private static BigDecimal toBigDecimalFromList(List<?> list) {
        Object element = list.get(2);
        if (element instanceof BigDecimal) {
            return (BigDecimal) element;
        } else if (element instanceof Number) {
            return BigDecimal.valueOf(((Number) element).doubleValue());
        } else {
            throw new IllegalArgumentException("元素必须是数字类型");
        }
    }

    private ExecuteParam handleExecuteParam(ViewExecuteParam viewExecuteParam, PageInfo pageInfo, String classifyColumn, String statisticsColumn) {
        viewExecuteParam.setPageInfo(new PageInfo());
        viewExecuteParam.getPageInfo().setPageNum(pageInfo.getPageNum());
        viewExecuteParam.getPageInfo().setPageSize(Math.min(pageInfo.getPageSize(), Integer.MAX_VALUE));
        viewExecuteParam.getPageInfo().setTotal(Integer.MAX_VALUE);

        List<GroupByOperator> groupByOperators = new ArrayList<>();
        GroupByOperator groupByOperator = new GroupByOperator();
        groupByOperator.setColumn(classifyColumn);
        groupByOperator.setAlias(classifyColumn);
        groupByOperators.add(groupByOperator);
        List<AggregateOperator> aggregateOperators = new ArrayList<>();
        AggregateOperator countOperator = new AggregateOperator();
        countOperator.setAlias("count");
        countOperator.setColumn(classifyColumn);
        countOperator.setSqlOperator(AggregateOperator.SqlOperator.COUNT);
        aggregateOperators.add(countOperator);
        if (ObjectUtil.isNotEmpty(statisticsColumn)) {
            AggregateOperator statisticsOperator = new AggregateOperator();
            statisticsOperator.setAlias("total");
            statisticsOperator.setColumn(statisticsColumn);
            statisticsOperator.setSqlOperator(AggregateOperator.SqlOperator.SUM);
            aggregateOperators.add(statisticsOperator);
        }
        viewExecuteParam.setGroups(groupByOperators);
        viewExecuteParam.setAggregators(aggregateOperators);
        Set<SelectColumn> columns = Collections.singleton(SelectColumn.of(null, "*"));
        ExecuteParam queryParam = ExecuteParam.builder()
                .columns(viewExecuteParam.getColumns())
                .keywords(viewExecuteParam.getKeywords())
                .functionColumns(viewExecuteParam.getFunctionColumns())
                .aggregators(viewExecuteParam.getAggregators())
                .filters(viewExecuteParam.getFilters())
                .groups(viewExecuteParam.getGroups())
                .orders(viewExecuteParam.getOrders())
                .pageInfo(viewExecuteParam.getPageInfo())
                .includeColumns(columns)
                .concurrencyOptimize(true)
                .serverAggregate(false)
                .cacheEnable(viewExecuteParam.isCache())
                .cacheExpires(viewExecuteParam.getCacheExpires())
                .build();
        return queryParam;
    }

    //检查当前工程下是否存在此数据集名称
    private void checkDataSetNameExist(String dataSetName, Long projectId){
        LambdaQueryWrapper<DataSet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DataSet::getModelProjectId, projectId);
        queryWrapper.eq(DataSet::getName, dataSetName);
        List<DataSet> dataSets = dataSetDao.selectList(queryWrapper);
        Assert.isTrue(dataSets.size() == 0, "当前工程下存在同名数据集，请修改");
    }

    /**
     * 另存数据集
     * @param reSaveParam
     */
    @Transactional(rollbackFor = BusinessException.class)
    public void reSaveDataSet(ReSaveParam reSaveParam) throws Exception{
        checkDataSetNameExist(reSaveParam.getDatasetName(), reSaveParam.getModelProjectId());
        //保存基础数据
        DataSourceObject sourceObject = handleDataSet(reSaveParam);
        DatasourceConfig config = sourceObject.getConfig();
        DsPloy ploy = sourceObject.getPloy();
        DataSetStore dataSetStore = sourceObject.getDataSetStore();
        //同步数据到新的数据集中
        AsyncUtil.call(() -> synchronizeData(config, ploy, dataSetStore, reSaveParam) );
    }

    //保存数据集信息
    private Long saveDataSet(ReSaveParam reSaveParam){
        DataSet dataSet = new DataSet();
        dataSet.setModelProjectId(reSaveParam.getModelProjectId());
        dataSet.setName(reSaveParam.getDatasetName());
        dataSet.setType(DataSetTypeEnum.COPY_COLLECTION.getType());
        dataSet.setCreator(LoginHelper.getUsername());
        dataSet.setTenantId(LoginHelper.getTenantId());
        dataSet.setUpdateTime(new Date());
        dataSet.setCreateTime(new Date());
        dataSet.setStatus(DataSetStatusEnum.WAIT.getCode());
        //保存数据到数据库
        dataSetDao.insert(dataSet);
        return dataSet.getId();
    }

    //针对获取不到数据集id情况的数据处理
    private DataSourceObject handleDataSet(ReSaveParam reSaveParam) throws Exception{
        Long setId = saveDataSet(reSaveParam);
        DataSetStore dataSetStore = new DataSetStore();
        dataSetStore.setDataSetId(setId);
        dataSetStore.setDataBase("jdbc:clickhouse://" + clickHouseProperties.getHost()  +"/" + clickHouseProperties.getDatabase());
        String collection = DataSetTypeEnum.COPY_COLLECTION.getPrefix() + "_" + setId;
        dataSetStore.setCollection(collection);
        dataSetStore.setDistributeCollection(String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collection));

        DatasourceConfig config = buildDatasourceConfig(setId, reSaveParam);
        DsPloy ploy = dsPloyFactory.get(config.getDatasourceTypeId()).orElseThrow(() -> new BusinessException("暂时不支持导入该数据库"));
        Assert.isTrue(ploy.test(config), () -> new BusinessException("数据源不存在, 请检查IP/用户名密码/表等配置信息是否正确"));
        List<String> list = ploy.columns(config);
        Assert.notEmpty(list,  () -> new BusinessException("获取字段异常，请检查"));
        if(HandleType.UPDATE.equals(reSaveParam.getHandleType())){
            list.add(DataSetConstants.DEL_FLAG);
        }
        List<String> columns = StringUtil.rename(list);
        dataSetStore.setColumns(JSONObject.toJSONString(columns));
        dataSetStore.setStatus(GlobalConstants.STATUS_0);
        dataSetStoreDao.insert(dataSetStore);

        DataSourceObject dataSourceObject = new DataSourceObject(config, ploy, dataSetStore);
        return dataSourceObject;
    }

    //写入mysql表中
    /*private DataSourceObject saveInMysql(ReSaveParam reSaveParam) throws Exception{
        Long setId = saveDataSet(reSaveParam);
        DataSetStore dataSetStore = new DataSetStore();
        dataSetStore.setDataSetId(setId);
        dataSetStore.setDataBase("jdbc:clickhouse://" + clickHouseProperties.getHost()  +"/" + clickHouseProperties.getDatabase());
        String collection = DataSetTypeEnum.COPY_COLLECTION.getPrefix() + "_" + setId;
        dataSetStore.setCollection(collection);
        dataSetStore.setDistributeCollection(String.format(DataSetConstants.DISTRIBUTE_TABLE_NAME, collection));

        DatasourceConfig config = buildDatasourceConfig(setId, reSaveParam);
        DsPloy ploy = dsPloyFactory.get(config.getDatasourceTypeId()).orElseThrow(() -> new BusinessException("暂时不支持导入该数据库"));
        Assert.isTrue(ploy.test(config), "数据源不存在, 请检查IP/用户名密码/表等配置信息是否正确");
        List<String> list = ploy.columns(config);
        if(HandleType.UPDATE.equals(reSaveParam.getHandleType())){
            list.add(DataSetConstants.DEL_FLAG);
        }
        List<String> columns = StringUtil.rename(list);
        dataSetStore.setColumns(JSONObject.toJSONString(columns));
        dataSetStore.setStatus(GlobalConstants.STATUS_0);
        dataSetStoreDao.insert(dataSetStore);

        DataSourceObject dataSourceObject = new DataSourceObject(config, ploy, dataSetStore);
        return dataSourceObject;
    }*/
    /**
     * 同步数据
     * @param config  配置
     * @param ploy    策略
     * @param dataSetStore 数据存储信息
     */
    public void synchronizeData(DatasourceConfig config, DsPloy ploy, DataSetStore dataSetStore, ReSaveParam reSaveParam) {
        long start = System.currentTimeMillis();
        String collectionName = dataSetStore.getCollection();
        HandleType handleType = reSaveParam.getHandleType();
        Boolean isLocalSource = reSaveParam.getIsLocalSource();
        // 修改同步状态
        resetStatus(config.getTempId(), DataSetStatusEnum.PROCESSING.getCode());
        clickHouseService.dropTable(collectionName, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        clickHouseService.dropTable(dataSetStore.getDistributeCollection(), DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
        // 创建本地表和分布式表
        TableDefinitionDTO tableDefinitionDTO = createTableDefinition(config, collectionName, dataSetStore.getDistributeCollection(), ploy);
        if(handleType.equals(HandleType.UPDATE)){
            Map<String, CHDataTypeEnum> enumMap = tableDefinitionDTO.getColumns();
            enumMap.put(DataSetConstants.DEL_FLAG, CHDataTypeEnum.String);
            tableDefinitionDTO.setColumns(enumMap);

            Map<String, Boolean> columnNullable = tableDefinitionDTO.getColumnNullable();
            columnNullable.put(DataSetConstants.DEL_FLAG, false);
            tableDefinitionDTO.setColumnNullable(columnNullable);
        }
        clickHouseService.createLocalTable(tableDefinitionDTO);
        clickHouseService.createClusterTable(tableDefinitionDTO);

        // 缓存清空
        RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, dataSetStore.getDistributeCollection()), 0);
        // copy遍历插入
        ploy.parallelCopy(reSaveParam, config, (list, total) -> {
            if (CollUtil.isEmpty(list)) {
                return true;
            }
            List<String> columnList = JSONObject.parseArray(dataSetStore.getColumns(), String.class);
            //int count = clickHouseService.batchInsert(dataSetStore.getDistributeCollection(), columnList , list);
            //log.info("写入数据:{}条", count);
            try {
                clickHouseImportService.batchImport(dataSetStore.getDistributeCollection(),list, columnList);
                // 缓存
                RedisUtil.set(String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, dataSetStore.getDistributeCollection()), total);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return true;
        }, (conf, total) -> {
            resetStatus(conf.getTempId(), DataSetStatusEnum.SUCCESS.getCode());
            dataSetStore.setTotal(total);
            dataSetStore.setStatus(DataSetStatusEnum.SUCCESS.getCode());
            dataSetStoreDao.updateById(dataSetStore);
            addReference(dataSetStore.getDistributeCollection());
            long end = System.currentTimeMillis();
            System.out.println("执行时间： " + ((end - start) / 1000) + "s");
        });
    }


    /**
     * 重置同步状态
     * @param id 配置id
     */
    public void resetStatus(Long id, Integer status) {
        DataSet dataSet = dataSetDao.selectById(id);
        if(dataSet != null){
            dataSet.setStatus(status);
            dataSet.setUpdateTime(new Date());
            dataSet.setErrMsg("");
            dataSetDao.updateById(dataSet);
        }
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


    private DatasourceConfig buildDatasourceConfig(long datasetId, ReSaveParam reSaveParam) {
        DatasourceConfig config = new DatasourceConfig();
        config.setModelProjectId(reSaveParam.getModelProjectId());
        config.setTempId(datasetId);
        //当部分模块获取不到原始数据集id，前端传递的数据集id和tableName是一致的
        if(LongParseUtil.isLong(reSaveParam.getDataSetId())){
            config.setDataSetId(Long.valueOf(reSaveParam.getDataSetId()));
        } else {
            config.setDataSetId(datasetId);
        }
        config.setDbTable(reSaveParam.getTableName());
        Boolean localSource = reSaveParam.getIsLocalSource();
        config.setDatasourceTypeId(LongParseUtil.isLong(reSaveParam.getTableName()) ? DataSourceTypeEnum.OTHER_DATASOURCE.code() : DataSourceTypeEnum.CLICK_HOUSE.code());
        config.setTimeout(1000l);
        config.setHost(clickHouseProperties.getHost());
        config.setDbName(clickHouseProperties.getDatabase());
        config.setUserName(clickHouseProperties.getUsername());
        config.setPassword(clickHouseProperties.getPassword());
        return config;
    }

}
