package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.dto.DbQueryDataDTO;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.RSAUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDBDao;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.ShareTokenDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.SupportedFunctionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataView;
import com.ikas.ai.resourcecenter.module.datasource.service.DataProviderService;
import com.ikas.ai.resourcecenter.module.datasource.service.PermissionCheckService;
import com.ikas.ai.resourcecenter.utils.AESUtil;
import com.ikas.ai.resourcecenter.utils.CommonUtil;
import com.ikas.constants.DataConstants;
import com.ikas.dataprovider.enums.*;
import com.ikas.dataprovider.manager.DataProviderManager;
import com.ikas.dataprovider.model.*;
import com.ikas.dataprovider.model.params.ViewExecuteParam;
import com.ikas.dataprovider.script.QueryScript;
import com.ikas.dataprovider.utils.DBUrlUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.sql.*;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@SuppressWarnings("all")
public class DataProviderServiceImpl implements DataProviderService {

    // build in variables
    private static final String VARIABLE_NAME = "DIGITAL_USER_NAME";

    private static final String VARIABLE_USERNAME = "DIGITAL_USER_USERNAME";

    private static final String VARIABLE_EMAIL = "DIGITAL_USER_EMAIL";

    private static final String VARIABLE_ID = "DIGITAL_USER_ID";

    private static final String ALIAS_NAME = "aliasName";

    private static final String TABLE_NAME = "tableName";

    private static final String SCHEMAS = "schemas";

    private static final String SERVER_AGGREGATE = "serverAggregate";
    //操作对象 数据源配置 允许访问的表
    private static final String CONFIG_OPERATION_OBJECT = "operationObject";

    private static final List<String> GAUSS_DB_TABLE = Lists.newArrayList("pg_type_nonstrict_basic_value", "vb_login_info");

    private ObjectMapper objectMapper;
    @Resource
    private PermissionCheckService permissionCheckService;
    @Resource
    private DataProviderManager dataProviderManager;
    @Resource
    private DataSourceDAO dataSourceDAO;
    @Resource
    private AuthorizationDBDao authorizationDBDao;

    @Value("${rsa.private.key}")
    private String privateKey;

    private static final Map<String, Pattern> JDBC_URL_PATTERN_MAP = new HashMap<String, Pattern>() {{
        put("TDEngine3", Pattern.compile("jdbc:TAOS-RS://[\\d.]+:\\d+(,[\\d.]+:\\d+)*(/[a-zA-Z0-9_]+)?(\\?.*)?"));
        put("MySQL", Pattern.compile("jdbc:mysql://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("Doris", Pattern.compile("jdbc:mysql://[\\d.]+:\\d+(,[\\d.]+:\\d+)*(/[a-zA-Z0-9_]+)?(\\?.*)?"));
        put("ClickHouse", Pattern.compile("jdbc:clickhouse://[\\d.]+:\\d+(,[\\d.]+:\\d+)*(/[a-zA-Z0-9_]+)?(\\?.*)?"));
        put("SqlServer", Pattern.compile("jdbc:sqlserver://[\\d.]+:\\d+;databaseName=[a-zA-Z0-9_]+;trustServerCertificate=[a-zA-Z]+"));
        put("PgSQL", Pattern.compile("jdbc:postgresql://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("DM", Pattern.compile("jdbc:dm://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("KingBase", Pattern.compile("jdbc:kingbase8://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("Presto", Pattern.compile("jdbc:presto://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("Oracle", Pattern.compile("jdbc:oracle:thin:@[\\d.]+:\\d+:[a-zA-Z0-9_]+"));
        put("openPlant", Pattern.compile("jdbc:openplant://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
        put("GaussDB", Pattern.compile("jdbc:postgresql://[\\d.]+:\\d+/[a-zA-Z0-9_]+(\\?.*)?"));
    }};


    //返回允许访问的表名 操作对象过滤
    public static Set<String> operationObjectFilter(Set<String> tables, DataSource source) {
        JSONObject config = JSONObject.parseObject(source.getConfig());
        String operationObject = (String) config.getOrDefault(CONFIG_OPERATION_OBJECT, "");
        //没有限定表名
        if (StringUtils.isBlank(operationObject)) return tables;
        //允许访问的表名
        String[] allows = operationObject.split(",");
        Set<String> reserves = new HashSet<>();
        for (String allow : allows) {
            if (tables.contains(allow)) {
                reserves.add(allow);
            }
        }
        return reserves;
    }

    //查询表名
    @Override
    public Set<String> readTablesFilter(String database, DataSource dataSource, SysUser user) throws SQLException {
        //从数据库中获取表列表
        DataProviderSource dataProviderSource = parseDataProviderConfig(dataSource);
        Set<String> readTables = dataProviderManager.readTables(dataProviderSource, database);
        return readTables;
    }


    @PostConstruct
    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public List<DataProviderInfo> getSupportedDataProviders() {
        return dataProviderManager.getSupportedDataProviders();
    }

    /**
     * 获取数据源模板信息
     *
     * @param type
     * @return
     * @throws IOException
     */
    @Override
    public DataProviderConfigTemplate getSourceConfigTemplate(String type) throws IOException {
        return dataProviderManager.getSourceConfigTemplate(type);
    }

    /**
     * 测试连接公共方法
     *
     * @param source 数据源信息
     * @return
     */
    @Override
    public Object testConnection(DataProviderSource source) {
        Map<String, Object> properties = source.getProperties();
        if (!CollectionUtils.isEmpty(properties)) {
            for (Map.Entry<String, Object> entry : properties.entrySet()) {
                Object val = entry.getValue();
                if (val instanceof String) {
                    //对密码进行解密操作
                    properties.put(entry.getKey(), decryptValue(val.toString()));
                }
            }
        }
        try {
            Future<Object> objectFuture = ThreadUtil.execAsync(() -> dataProviderManager.testConnection(source));
            return objectFuture.get(6, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("数据库连接失败，请检查参数设置是否正确！！！");
        }

    }

    @Override
    public Object testJDBCConnection(DataProviderSource config) throws Exception {
        String dbType = config.getProperties().get("dbType").toString();
        String url = config.getProperties().get("url").toString();
        Pattern pattern = JDBC_URL_PATTERN_MAP.get(dbType);
        if (pattern == null) {
            throw new BusinessException("请补充sql对应JDBC URL的正则表达式");
        }
        if (!pattern.matcher(url).matches() || !DBUrlUtil.checkUrl(url)) {
            throw new BusinessException("URL不合法，请修改");
        }
        String password = config.getProperties().get("password").toString();
        String decode = RSAUtils.decode(password, privateKey);
        config.getProperties().put("password", decode);
        if (!CollectionUtils.isEmpty(config.getProperties())) return testConnection(config);
        DataSource dataSource = dataSourceDAO.selectById(Long.valueOf(config.getSourceId()));
        if (Objects.isNull(dataSource)) return false;
        return testConnection(parseDataProviderConfig(dataSource));
    }

    @Override
    public Set<String> readAllCatalogs(Long sourceId) throws SQLException {
        DataSource source = dataSourceDAO.selectById(sourceId);
        Assert.notNull(source, "数据源不存在");
        passwordHandle(source);
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        return dataProviderManager.readAllCatalogs(dataProviderSource);
    }

    @Override
    public Set<String> readAllCatalogs(DataSource dataSource) throws SQLException {
        DataProviderSource dataProviderSource = parseDataProviderConfig(dataSource);
        return dataProviderManager.readAllCatalogs(dataProviderSource);
    }

    @Override
    public Set<String> readAllDatabases(TestExecuteParamDTO dto) {
        DataSource source = dataSourceDAO.selectById(Long.valueOf(dto.getSourceId()));
        Assert.notNull(source, "数据源不存在");
        Set<String> databases = null;
        if ("openPlant".equalsIgnoreCase(source.getSubType())) {
            //只有一个数据库
            databases = Sets.newHashSet("RTDB");
        } else {
            source.setCatalog(dto.getCatalogName());
            databases = readAllDatabases(source);
        }
        return databases;
    }

    /**
     * 根据数据源id获取所有数据库列表名称
     *
     * @param sourceId 数据源id
     * @return
     */
    @Override
    public Set<String> readAllDatabases(String sourceId) {
        DataSource source = dataSourceDAO.selectById(Long.valueOf(sourceId));
        Assert.notNull(source, "数据源不存在");
        Set<String> databases = readAllDatabases(source);
        return databases;
    }

    /**
     * 根据数据源信息获取当前所有数据库列表名称
     *
     * @param source 数据源实体
     * @return
     */
    @Override
    public Set<String> readAllDatabases(DataSource source) {
        passwordHandle(source);
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        try {
            Set<String> databases = dataProviderManager.readAllDatabases(dataProviderSource);
            return databases;
        } catch (Exception e) {
            log.error("连接异常, 无法读取数据库信息, " + e.getMessage());
            return new HashSet<>();
        }
    }

    @Override
    public Set<String> readTables(TestExecuteParamDTO dto) throws SQLException {
        DataSource source = dataSourceDAO.selectById(Long.valueOf(dto.getSourceId()));
        if (Objects.isNull(source)) return null;
        passwordHandle(source);
        source.setCatalog(dto.getCatalogName());
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //授权过滤和操作对象过滤
        Set<String> tableList = readTablesFilter(dto.getDatabaseName(), source, user);
        //gaussDB去除pg_type_nonstrict_basic_value，vb_login_info这两个系统表
        if (JdbcTypeEnum.GaussDB.name().equals(source.getSubType())) {
            tableList = tableList.stream().filter(i -> !GAUSS_DB_TABLE.contains(i)).collect(Collectors.toSet());
        }
        return tableList;
    }

    /**
     * 根据数据源id和数据库名称获取表列表名称 这里需要根据业务进行表的过滤
     *
     * @param sourceId 数据源id
     * @param database 数据库名称
     * @return
     * @throws SQLException
     */
    @Override
    public Set<String> readTables(String sourceId, String database) throws SQLException {
        DataSource source = dataSourceDAO.selectById(Long.valueOf(sourceId));
        if (Objects.isNull(source)) return null;
        passwordHandle(source);
        SysUser user = LoginHelper.getLoginUser();
        CommonUtil.checkUser(user);
        //授权过滤和操作对象过滤
        return readTablesFilter(database, source, user);
    }

    /**
     * 根据数据源信息和数据库名称获取表列表名称
     *
     * @param dataSource 数据源信息
     * @param database   数据库名称
     * @return
     */
    @Override
    public Set<String> readTables(DataSource dataSource, String database) {
        DataProviderSource dataProviderSource = parseDataProviderConfig(dataSource);
        try {
            return dataProviderManager.readTables(dataProviderSource, database);
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("连接异常，无法读取数据库信息！！！");
        }
    }

    @Override
    public Set<Column> readTableColumns(TestExecuteParamDTO dto) {
        DataSource source = dataSourceDAO.selectById(dto.getSourceId());
        passwordHandle(source);
        source.setCatalog(dto.getCatalogName());
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        try {
            Set<Column> columns = dataProviderManager.readTableColumns(dataProviderSource, dto.getDatabaseName(), dto.getTableName());
            return columns;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("连接异常，无法读取数据库信息！！！");
        }
    }

    /**
     * 根据数据源id ， 数据库， 表名称去查询表的列字段集合
     *
     * @param sourceId 数据源id
     * @param database 数据库名称
     * @param table    表名称
     * @return
     */
    @Override
    public Set<Column> readTableColumns(String sourceId, String database, String table) {
        DataSource source = dataSourceDAO.selectById(sourceId);
        passwordHandle(source);
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        try {
            Set<Column> columns = dataProviderManager.readTableColumns(dataProviderSource, database, table);
            return columns;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BusinessException("连接异常，无法读取数据库信息！！！");
        }
    }

    /**
     * 数据源信息转换
     *
     * @param source
     * @return
     */
    @Override
    public DataProviderSource parseDataProviderConfig(DataSource source) {
        DataProviderSource providerSource = new DataProviderSource();
        try {
            if (ObjectUtil.isNull(source)) {
                return providerSource;
            }
            providerSource.setSourceId(String.valueOf(source.getId()));
            providerSource.setType(source.getType() != null ? source.getType().name() : "JDBC");
            providerSource.setName(source.getName());
            providerSource.setCatalog(source.getCatalog());
            Map<String, Object> properties = new HashMap<>(8);
            if (StringUtils.isNotBlank(source.getConfig())) {
                properties = objectMapper.readValue(source.getConfig(), HashMap.class);
            }
            // decrypt values
            Map<String, Object> finalProperties = properties;
            Set<String> keySet = properties.keySet();
            List list = new ArrayList();
            for (String key : keySet) {
                Object value = properties.get(key);
                if (value instanceof String) {
                    String dq = decryptValue(value.toString());
                    finalProperties.put(key, dq);
                }
                if (SCHEMAS.equals(key)) {
                    ArrayList arr = (ArrayList) properties.get(key);
                    for (Object o : arr) {
                        LinkedHashMap map = (LinkedHashMap) o;
                        String alias = (String) map.get(ALIAS_NAME);
                        if (Objects.nonNull(alias)) {
                            map.put(TABLE_NAME, alias);
                        }
                        list.add(map);
                    }
                }
            }
            finalProperties.put(SCHEMAS, list);
            providerSource.setProperties(finalProperties);
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(e.getMessage());
        }
        return providerSource;
    }

    @Override
    public Dataframe shareExecute(String username, ShareTokenDTO shareTokenDTO, ViewExecuteParam executeParam) throws Exception {
        validateExecutePermission(shareTokenDTO.getAuthorizedToken(), executeParam);
        return execute(username, executeParam, false);
    }

    @Override
    public void enable(String sourceId) {
        DataSource source = dataSourceDAO.selectById(sourceId);
        if (Objects.isNull(source) || (source.getUseState() != null && Objects.equals(GlobalConstants.STATUS_0, source.getUseState()))) {
            //禁用
            throw new BusinessException("该数据集已被禁用！");
        }
    }

    @Override
    public void enableByView(String viewId) {
//        DataView dataView = dataViewDAO.selectById(viewId);
//        if (Objects.isNull(dataView)) {
//            throw new BusinessException("该视图不存在！");
//        }
//        DataSource source = dataSourceDAO.selectById(dataView.getSourceId());
//        if (Objects.isNull(source) || (source.getUseState() != null && Objects.equals(GlobalConstants.STATUS_0, source.getUseState()))) {
//            //禁用
//            throw new BusinessException("该数据集已被禁用！");
//        }
    }

    @Override
    public SupportedFunctionDTO supportedStdFunctionList(String sourceId) {
        DataSource source = dataSourceDAO.selectById(sourceId);
        Assert.notNull(source, "数据集不存在");
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        Set<StdSqlOperatorEnum> stdSqlOperatorEnums = dataProviderManager.supportedStdFunctions(dataProviderSource);
        return buildSupportedFunctionDTO(stdSqlOperatorEnums);
    }

    private SupportedFunctionDTO buildSupportedFunctionDTO(Set<StdSqlOperatorEnum> stdSqlOperatorEnums) {
        SupportedFunctionDTO supportedFunctionDTO = new SupportedFunctionDTO();
        //字符串
        Set<StdSqlOperatorEnum> stringOperatorEnum = StdSqlOperatorEnum.getStringOperatorEnum();
        stringOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setStringOperatorEnumSet(stringOperatorEnum);
        //数学操作
        Set<StdSqlOperatorEnum> mathOperatorEnum = StdSqlOperatorEnum.getMathOperatorEnum();
        mathOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setMathOperatorEnumSet(mathOperatorEnum);
        //日期操作
        Set<StdSqlOperatorEnum> dateOperatorEnum = StdSqlOperatorEnum.getDateOperatorEnum();
        dateOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setDateOperatorEnumSet(dateOperatorEnum);
        //日期聚合
        Set<StdSqlOperatorEnum> dateAggregateOperatorEnum = StdSqlOperatorEnum.getDateAggregateOperatorEnum();
        dateAggregateOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setDateAggregateOperatorEnumSet(dateAggregateOperatorEnum);
        //逻辑操作
        Set<StdSqlOperatorEnum> logicOperatorEnum = StdSqlOperatorEnum.getLogicOperatorEnum();
        logicOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setLogicOperatorEnumSet(logicOperatorEnum);
        //聚合操作
        Set<StdSqlOperatorEnum> aggregateOperatorEnum = StdSqlOperatorEnum.getAggregateOperatorEnum();
        aggregateOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setAggregateOperatorEnumSet(aggregateOperatorEnum);
        //转换操作
        Set<StdSqlOperatorEnum> castOperatorEnum = StdSqlOperatorEnum.getCastOperatorEnum();
        castOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setCastOperatorEnumSet(castOperatorEnum);
        //其他
        Set<StdSqlOperatorEnum> otherOperatorEnum = StdSqlOperatorEnum.getOtherOperatorEnum();
        otherOperatorEnum.retainAll(stdSqlOperatorEnums);
        supportedFunctionDTO.setOtherOperatorEnumSet(otherOperatorEnum);
        //全部
        supportedFunctionDTO.setAllEnumSet(stdSqlOperatorEnums);
        return supportedFunctionDTO;
    }

    private void validateExecutePermission(String authorizedToken, ViewExecuteParam executeParam) {
        if (StringUtils.isBlank(authorizedToken)) {
            throw new BusinessException("访问权限不足！");
        }
        /*ShareAuthorizedTokenDTO shareAuthorizedToken = AESUtil.decrypt(authorizedToken, SpringContextHolder.getTokenSecret(), ShareAuthorizedTokenDTO.class);
        if (Objects.nonNull(shareAuthorizedToken.getResourceType()) && !"VIEW".equals(shareAuthorizedToken.getResourceType()) || !shareAuthorizedToken.getResourceId().equals(executeParam.getViewId())) {
            throw new BusinessException("访问权限不足！");
        }*/
    }

    /**
     * 测试执行。
     * : 权限变量不生效。
     * : 系统变量不生效。
     * : 查询变量使用默认值。
     *
     * @return 执行结果
     */
    @Override
    public Dataframe testExecute(TestExecuteParamDTO dto) {
        dto.setScript(DataViewOperatorEnum.replaceCompareCharacter(dto.getScript()));
        //查找实体
        DataSource source = dto.getDataSource();
        if (source == null) {
            Assert.notBlank(dto.getSourceId(), "数据源不存在");
            source = dataSourceDAO.selectById(dto.getSourceId());
        }
        passwordHandle(source);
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
        DataProviderSource providerSource = parseDataProviderConfig(source);
        // TDENGINE不支持超级表数据预览
        tdengineSuperTableHandle(source, providerSource, dto);
        ExecuteParam executeParam = ExecuteParam
                .builder()
                .pageInfo(Page.builder().pageNum(dto.getPageNum()).pageSize(dto.getPageSize()).total(dto.getDataTotal()).countTotal(true).build())
                .includeColumns(Collections.singleton(SelectColumn.of(null, "*")))
                .columns(dto.getColumns())
                .filters(dto.getFilters())
                .joinColumns(dto.getJoinColumns())
                .serverAggregate((boolean) providerSource.getProperties().getOrDefault(SERVER_AGGREGATE, false))
                .cacheEnable(false)
                .dbType(source.getSubType())
                .build();
        Dataframe dataframe = null;
        try {
            dataframe = dataProviderManager.execute(providerSource, queryScript, executeParam);
        } catch (Exception e) {
            log.error("查询失败，请检查配置是否正确：" + e.getMessage());
            throw new BusinessException("查询失败，请检查配置是否正确");
        }
        return dataframe;
    }

    private void tdengineSuperTableHandle(DataSource source, DataProviderSource providerSource, TestExecuteParamDTO dto) {
        if (StrUtil.equalsIgnoreCase(source.getSubType(), DBTypeEnum.TDENGINE3.name())) {
            Map<String, Object> properties = providerSource.getProperties();
            String url = properties.get("url").toString();
            String driverClass = properties.get("driverClass").toString();
            String user = properties.get("user").toString();
            String password = properties.get("password").toString();
            try {
                Class.forName(driverClass);
                // 正则匹配，如果是集群模式的url，则随机取一个ip访问
                if (DBUrlUtil.checkUrl(url)) {
                    List<String> urls = DBUrlUtil.handleUrl(url);
                    Random random = new Random();
                    int i = random.nextInt(urls.size());
                    url = urls.get(i);
                }
                Connection connection = DriverManager.getConnection(url, user, password);
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("SHOW STABLES");
                List<String> resultList = new ArrayList<>();

                while (resultSet.next()) {
                    String name = resultSet.getString("stable_name");
                    resultList.add(name);
                }
                if (resultList.contains(dto.getTableName())) {
                    throw new BusinessException("超级表不支持数据预览");
                }
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 图表执行
     *
     * @param viewExecuteParam
     * @return
     * @throws Exception
     */
    @Override
    public Dataframe execute(String username, ViewExecuteParam viewExecuteParam) throws Exception {
        return execute(username, viewExecuteParam, true);
    }

    /**
     * 图表执行
     *
     * @param viewExecuteParam
     * @return
     * @throws Exception
     */
    @Override
    public Dataframe execute(String username, ViewExecuteParam viewExecuteParam, boolean checkViewPermission) throws Exception {
        return null;
//        if (viewExecuteParam.isEmpty()) {
//            return Dataframe.empty();
//        }
//        //datasource and view
//        DataView view = dataViewDAO.selectById(viewExecuteParam.getViewId());
//        DataSource source = dataSourceDAO.selectById(view.getSourceId());
//        DataProviderSource providerSource = parseDataProviderConfig(source);
//
//        List<ScriptVariable> variables = parseVariables(username, view, viewExecuteParam);
//        QueryScript queryScript = QueryScript.builder()
//                .test(false)
//                .sourceId(String.valueOf(source.getId()))
//                .script(view.getScript())
//                .scriptType(view.getType() == null ? ScriptTypeEnum.SQL : ScriptTypeEnum.valueOf(view.getType()))
//                .variables(variables)
//                .schema(parseSchema(view.getModel()))
//                .build();
//
//        if (viewExecuteParam.getPageInfo().getPageNum() < 1) {
//            viewExecuteParam.getPageInfo().setPageNum(1);
//        }
//
//        viewExecuteParam.getPageInfo().setPageSize(Math.min(viewExecuteParam.getPageInfo().getPageSize(), Integer.MAX_VALUE));
//
//        ExecuteParam queryParam = ExecuteParam.builder()
//                .columns(viewExecuteParam.getColumns())
//                .keywords(viewExecuteParam.getKeywords())
//                .functionColumns(viewExecuteParam.getFunctionColumns())
//                .aggregators(viewExecuteParam.getAggregators())
//                .filters(viewExecuteParam.getFilters())
//                .groups(viewExecuteParam.getGroups())
//                .orders(viewExecuteParam.getOrders())
//                .pageInfo(viewExecuteParam.getPageInfo())
////                .includeColumns(columns)
//                .concurrencyOptimize(viewExecuteParam.isConcurrencyControl())
//                .serverAggregate((boolean) providerSource.getProperties().getOrDefault(SERVER_AGGREGATE, false))
//                .cacheEnable(viewExecuteParam.isCache())
//                .cacheExpires(viewExecuteParam.getCacheExpires())
//                .build();
//
//        Dataframe dataframe = dataProviderManager.execute(providerSource, queryScript, queryParam);
//
//        if (!viewExecuteParam.isScript()) {
//            dataframe.setScript(null);
//        }
//        return dataframe;
    }

    private List<ScriptVariable> parseVariables(String username, DataView view, ViewExecuteParam param) {
        //通用变量
        // view自定义变量
        List<ScriptVariable> variables = new LinkedList<>(getViewVariables(username, view.getId()));
        variables.stream()
                .filter(v -> v.getType().equals(VariableTypeEnum.QUERY.name()))
                .forEach(v -> {
                    //通过参数传值，进行参数替换
                    if (!CollectionUtils.isEmpty(param.getParams()) && param.getParams().containsKey(v.getName())) {
                        v.setValues(param.getParams().get(v.getName()));
                    } else {
                        //没有参数传值，如果是表达式类型作为默认值，在没有给定值的情况下，改变变量类型为表达式
                        if (v.isExpression()) {
                            v.setValueType(ValueTypeEnum.FRAGMENT);
                        }
                    }
                });
        return variables;
    }

    private List<ScriptVariable> getViewVariables(String username, Long viewId) {
        return null;
//        return dataVariableDAO.listViewVarValuesByUser(username, viewId)
//                .stream()
//                .map(item -> {
//                    ScriptVariable scriptVariable = new ScriptVariable();
//                    BeanUtils.copyProperties(item, scriptVariable);
//                    return scriptVariable;
//                })
//                .collect(Collectors.toList());
    }

    /**
     * 获取大屏支持函数列表
     *
     * @param sourceId
     * @return
     */
    @Override
    public Set<StdSqlOperatorEnum> supportedStdFunctions(String sourceId) {
        DataSource source = dataSourceDAO.selectById(sourceId);
        Assert.notNull(source, "数据集不存在");
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        return dataProviderManager.supportedStdFunctions(dataProviderSource);
    }

    @Override
    public boolean validateFunction(String sourceId, String snippet) {
        DataSource source = dataSourceDAO.selectById(sourceId);
        Assert.notNull(source, "数据集不存在");
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        return dataProviderManager.validateFunction(dataProviderSource, snippet);
    }

    @Override
    public String decryptValue(String value) {
        if (StringUtils.isEmpty(value)) {
            return value;
        }
        if (!value.startsWith(DataConstants.ENCRYPT_FLAG)) {
            return value;
        }
        try {
            return AESUtil.decrypt(value.replaceFirst(DataConstants.ENCRYPT_FLAG, ""));
        } catch (Exception e) {
            return value;
        }
    }

    @Override
    public void updateSource(DataSource dataSource) {
        DataProviderSource providerSource = parseDataProviderConfig(dataSource);
        dataProviderManager.updateSource(providerSource);
    }

    /**
     * 从 view 中解析配置的schema
     *
     * @param model view.model
     */
    private Map<String, Column> parseSchema(String model) {
        HashMap<String, Column> schema = new HashMap<>();
        if (StringUtils.isBlank(model)) {
            return schema;
        }

        JSONObject jsonObject = JSON.parseObject(model);
        try {
            if (jsonObject.containsKey("columns")) {
                jsonObject = jsonObject.getJSONObject("columns");
                for (String key : jsonObject.keySet()) {
                    JSONObject item = jsonObject.getJSONObject(key);
                    String[] names;
                    if (item.get("name") instanceof JSONArray) {
                        if (item.getJSONArray("name").size() == 1) {
                            String nameString = item.getJSONArray("name").getString(0);
                            try {
                                names = JSONObject.parseArray(nameString).toArray(new String[0]);
                            } catch (JSONException e) {
                                names = new String[]{nameString};
                            }
                        } else {
                            names = item.getJSONArray("name").toArray(new String[0]);
                        }
                    } else {
                        names = new String[]{item.getString("name")};
                    }
                    Column column = Column.of(ValueTypeEnum.valueOf(item.getString("type")), names);
                    schema.put(column.columnKey(), column);
                }
            } else if (jsonObject.containsKey("hierarchy")) {
                jsonObject = jsonObject.getJSONObject("hierarchy");
                for (String key : jsonObject.keySet()) {
                    JSONObject item = jsonObject.getJSONObject(key);
                    if (item.containsKey("children")) {
                        JSONArray children = item.getJSONArray("children");
                        if (children != null && children.size() > 0) {
                            for (int i = 0; i < children.size(); i++) {
                                JSONObject child = children.getJSONObject(i);
                                schema.put(child.getString("name"), Column.of(ValueTypeEnum.valueOf(child.getString("type")), child.getString("name").split("\\.")));
                            }
                        }
                    } else {
                        schema.put(key, Column.of(ValueTypeEnum.valueOf(item.getString("type")), key.split("\\.")));
                    }
                }
            } else {
                // 兼容1.0.0-beta.1以前的版本
                for (String key : jsonObject.keySet()) {
                    ValueTypeEnum type = ValueTypeEnum.valueOf(jsonObject.getJSONObject(key).getString("type"));
                    schema.put(key, Column.of(type, key));
                }
            }
        } catch (Exception e) {
            log.error("view model parse error", e);
        }
        return schema;
    }

    public DataSource passwordHandle(DataSource source) {
        JSONObject jsonObject = JSONObject.parseObject(source.getConfig());
        String decode = RSAUtils.decode(jsonObject.getString("password"), privateKey);
        jsonObject.put("password", decode);
        source.setConfig(jsonObject.toJSONString());
        return source;
    }

    @Override
    public Dataframe queryData(Long datasourceId, DbQueryDataDTO dbQueryDataDTO) {
        DataSource entity = dataSourceDAO.selectById(datasourceId);
        if (Objects.isNull(entity)) {
            throw new BusinessException("数据源不存在");
        }
        TestExecuteParamDTO dto = new TestExecuteParamDTO();
        dto.setSourceId(String.valueOf(datasourceId));
        dto.setPageNum(dbQueryDataDTO.getPage());
        dto.setPageSize(dbQueryDataDTO.getPageSize());
        dto.setDataTotal(dbQueryDataDTO.getDataTotal());
        dto.setScriptTypeEnum(ScriptTypeEnum.SQL);

        DataSource dataSource = dataSourceDAO.selectById(dto.getSourceId());
        if (StrUtil.equalsIgnoreCase(dataSource.getSubType(), "PRESTO")) {
            dto.setCatalogName(dataSource.getCatalog());
        }
        dto.setScript(dbQueryDataDTO.getSqlQuery());
        dto.setVariables(Collections.emptyList());
        dto.setTest(false);
        return testExecute(dto);
    }

    @Override
    public Set<String> readSchemas(TestExecuteParamDTO dto) {
        DataSource source = dataSourceDAO.selectById(Long.valueOf(dto.getSourceId()));
        Assert.notNull(source, "数据源不存在");
        Set<String> databases = null;

        source.setCatalog(dto.getCatalogName());
        passwordHandle(source);
        DataProviderSource dataProviderSource = parseDataProviderConfig(source);
        try {
            databases = dataProviderManager.readSchemas(dataProviderSource, source.getCatalog());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return databases;
    }

}
