package com.ikas.ai.server.module.dataprovider.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.parser.Feature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.ikas.ai.common.dataprovider.calcite.SqlParserUtils;
import com.ikas.ai.common.dataprovider.calcite.dialect.SqlStdOperatorSupport;
import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.jdbc.JdbcDriverInfo;
import com.ikas.ai.common.dataprovider.jdbc.JdbcProperties;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.dataprovider.exception.Exceptions;
import com.ikas.ai.server.module.dataprovider.jdbc.adapters.JdbcDataProviderAdapter;
import com.ikas.ai.server.module.dataprovider.service.DataProviderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.sql.SqlDialect;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.yaml.snakeyaml.Yaml;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Collectors;

@Slf4j
@SuppressWarnings("all")
public class JdbcDataProviderService extends DataProviderService {

    public static final String DEFAULT_ADAPTER = "com.ikas.ai.server.module.dataprovider.jdbc.adapters.JdbcDataProviderAdapter";

    private static final String JDBC_DRIVER_BUILD_IN = "config/jdbc-driver.yml";

    private static final String JDBC_DRIVER_EXT = "config/jdbc-driver-ext.yml";

    public static final String DB_TYPE = "dbType";

    public static final String USER = "user";

    public static final String PASSWORD = "password";

    public static final String URL = "url";

    public static final String DRIVER_CLASS = "driverClass";

    public static final String ENABLE_SPECIAL_SQL = "enableSpecialSQL";


    /**
     * 获取连接时最大等待时间（毫秒）
     */
    public static final Integer DEFAULT_MAX_WAIT = 30000;

    private final Map<String, JdbcDataProviderAdapter> cachedProviders = new ConcurrentSkipListMap<>();

    public Object test(DataProviderSource source) {
        JdbcProperties jdbcProperties = conv2JdbcProperties(source);
        return ProviderFactory.createDataProvider(source, false).test(jdbcProperties);
    }

    public Set<String> readAllDatabases(DataProviderSource source) throws SQLException {
        JdbcDataProviderAdapter adapter = matchProviderAdapter(source);
        return adapter.readAllDatabases();
    }

    public Set<String> readTables(DataProviderSource source, String database) throws SQLException {
        JdbcDataProviderAdapter adapter = matchProviderAdapter(source);
        return adapter.readAllTables(database);
    }

    public Set<Column> readTableColumns(DataProviderSource source, String database, String table) throws SQLException {
        JdbcDataProviderAdapter adapter = matchProviderAdapter(source);
        return adapter.readTableColumn(database, table);
    }

    /**
     * 读取表结构字段信息
     * @param jdbcProperties 数据源配置信息
     * @param database 数据库
     * @param table 数据表
     * @return
     * @throws SQLException
     */
    public Set<Column> readTableColumns(JdbcProperties jdbcProperties, String database, String table) throws SQLException {
        DataProviderSource source = new DataProviderSource();
        JdbcDataProviderAdapter adapter = matchProviderAdapter(source);
        return adapter.readTableColumn(database, table);
    }

    @Override
    public String getConfigDisplayName(String name) {
        return null;
    }

    @Override
    public String getConfigDescription(String name) {
        return null;
    }

    public Dataframe execute(DataProviderSource source, QueryScript script, ExecuteParam executeParam) throws Exception {
        JdbcDataProviderAdapter adapter = matchProviderAdapter(source);
        return adapter.executeOnSource(script, executeParam);
    }

    public String getType() {
        try {
            return getBaseInfo().getType();
        } catch (IOException e) {
            log.error("The JDBC Data Provider configuration file resolves error", e);
        }
        return null;
    }

    public JdbcProperties conv2JdbcProperties(Map<String,Object> map) {
        JdbcProperties jdbcProperties = new JdbcProperties();
        jdbcProperties.setDbType(map.get(DB_TYPE).toString().toUpperCase());
        jdbcProperties.setUrl(map.get(URL).toString());
        Object user = map.get(USER);
        if (user != null && StringUtils.isNotBlank(user.toString())) {
            jdbcProperties.setUser(user.toString());
        }
        Object password = map.get(PASSWORD);
        if (password != null && StringUtils.isNotBlank(password.toString())) {
            jdbcProperties.setPassword(password.toString());
        }
        String driverClass = map.getOrDefault(DRIVER_CLASS, "").toString();
        jdbcProperties.setDriverClass(StringUtils.isBlank(driverClass) ? ProviderFactory.getJdbcDriverInfo(jdbcProperties.getDbType()).getDriverClass() : driverClass);
        Object enableSpecialSQL = map.get(ENABLE_SPECIAL_SQL);

        if (enableSpecialSQL != null && "true".equals(enableSpecialSQL.toString())) {
            jdbcProperties.setEnableSpecialSql(true);
        }

        Object properties = map.get("properties");
        if (properties != null) {
            if (properties instanceof Map) {
                Properties prop = new Properties();
                prop.putAll((Map) properties);
                jdbcProperties.setProperties(prop);
            }
        }
        return jdbcProperties;
    }

    private static JdbcProperties conv2JdbcProperties(DataProviderSource config) {
        JdbcProperties jdbcProperties = new JdbcProperties();
        jdbcProperties.setDbType(config.getProperties().get(DB_TYPE).toString().toUpperCase());
        jdbcProperties.setUrl(config.getProperties().get(URL).toString());
        Object user = config.getProperties().get(USER);
        if (user != null && StringUtils.isNotBlank(user.toString())) {
            jdbcProperties.setUser(user.toString());
        }
        Object password = config.getProperties().get(PASSWORD);
        if (password != null && StringUtils.isNotBlank(password.toString())) {
            jdbcProperties.setPassword(password.toString());
        }
        String driverClass = config.getProperties().getOrDefault(DRIVER_CLASS, "").toString();
        jdbcProperties.setDriverClass(StringUtils.isBlank(driverClass) ?
                ProviderFactory.getJdbcDriverInfo(jdbcProperties.getDbType()).getDriverClass() :
                driverClass);

        Object enableSpecialSQL = config.getProperties().get(ENABLE_SPECIAL_SQL);

        if (enableSpecialSQL != null && "true".equals(enableSpecialSQL.toString())) {
            jdbcProperties.setEnableSpecialSql(true);
        }

        Object properties = config.getProperties().get("properties");
        if (properties != null) {
            if (properties instanceof Map) {
                Properties prop = new Properties();
                prop.putAll((Map) properties);
                jdbcProperties.setProperties(prop);
            }
        }
        return jdbcProperties;
    }

    private JdbcDataProviderAdapter matchProviderAdapter(DataProviderSource source) {
        JdbcDataProviderAdapter adapter;
        adapter = cachedProviders.get(source.getSourceId());
        if (adapter != null) {
            return adapter;
        }
        adapter = ProviderFactory.createDataProvider(source, true);
        cachedProviders.put(source.getSourceId(), adapter);
        return adapter;
    }

    public Set<StdSqlOperator> supportedStdFunctions(DataProviderSource source) {

        SqlDialect sqlDialect = matchProviderAdapter(source).getSqlDialect();

        if (!(sqlDialect instanceof SqlStdOperatorSupport)) {
            return super.supportedStdFunctions(source);
        }

        return ((SqlStdOperatorSupport) sqlDialect).supportedOperators();
    }

    public boolean validateFunction(DataProviderSource source, String snippet) {
        try {
            SqlParserUtils.parseSnippet(snippet);
        } catch (Exception e) {
            throw new BusinessException(e.getMessage());
        }
        return true;
    }

    /**
     * 从 view 中解析配置的schema
     * @param model view.model
     */
    public Map<String, Column> parseSchema(String model) {
        Map<String, Column> schema = new LinkedHashMap<>();
        if (StringUtils.isBlank(model)) {
            return schema;
        }

        JSONObject jsonObject = JSON.parseObject(model, Feature.OrderedField);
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
                        names = new String[]{Optional.ofNullable(item.getString("name")).orElse(key)};
                    }
                    Column column = Column.of(ValueType.valueOf(item.getString("type")), names);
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
                                schema.put(child.getString("name"), Column.of(ValueType.valueOf(child.getString("type")), child.getString("name").split("\\.")));
                            }
                        }
                    } else {
                        schema.put(key, Column.of(ValueType.valueOf(item.getString("type")), key.split("\\.")));
                    }
                }
            } else {
                // 兼容1.0.0-beta.1以前的版本
                for (String key : jsonObject.keySet()) {
                    ValueType type = ValueType.valueOf(jsonObject.getJSONObject(key).getString("type"));
                    schema.put(key, Column.of(type, key));
                }
            }
        } catch (Exception e) {
            log.error("view model parse error", e);
        }
        return schema;
    }

    public String getQueryKey(DataProviderSource config, QueryScript script, ExecuteParam executeParam) throws Exception {
        //找到不同的数据库适配器
        JdbcDataProviderAdapter adapter = matchProviderAdapter(config);
        return adapter.getQueryKey(script, executeParam);
    }

    public void close() throws IOException {

    }

    public static class ProviderFactory {

        private static final Map<String, JdbcDriverInfo> jdbcDriverInfoMap = new ConcurrentSkipListMap<>();

        public static JdbcDataProviderAdapter createDataProvider(DataProviderSource source, boolean init) {
            JdbcProperties prop = conv2JdbcProperties(source);
            List<JdbcDriverInfo> jdbcDriverInfos = loadDriverInfoFromResource();
            String dbType = prop.getDbType();
            List<JdbcDriverInfo> driverInfos = jdbcDriverInfos.stream().filter(item -> dbType.equals(item.getDbType())).collect(Collectors.toList());

            if (driverInfos.size() == 0) {
                Exceptions.msg("不支持的数据库类型", dbType);
            }
            if (driverInfos.size() > 1) {
                Exceptions.msg("Duplicated dbType " + dbType);
            }
            JdbcDriverInfo driverInfo = driverInfos.get(0);

            if (StringUtils.isNotBlank(prop.getDriverClass())) {
                driverInfo.setDriverClass(prop.getDriverClass());
            }
            JdbcDataProviderAdapter adapter = null;
            try {
                if (StringUtils.isNotBlank(driverInfo.getAdapterClass())) {
                    try {
                        Class<?> aClass = Class.forName(driverInfo.getAdapterClass());
                        adapter = (JdbcDataProviderAdapter) aClass.newInstance();
                    } catch (Exception e) {
                        log.error("Jdbc adapter class (" + driverInfo.getAdapterClass() + ") load error.use default adapter");
                    }
                }
                if (adapter == null) {
                    adapter = (JdbcDataProviderAdapter) Class.forName(DEFAULT_ADAPTER).newInstance();
                }
            } catch (Exception e) {
                log.error("Jdbc adapter class load error ", e);
            }
            if (adapter == null) {
                Exceptions.msg("数据库实例创建失败", prop.getDbType());
            }
            //!dbType.equals("TDENGINE3")
            if (init) {
                adapter.init(source, prop, driverInfo);
            }
            return adapter;
        }

        private static JdbcDriverInfo getJdbcDriverInfo(String dbType) {
            if (jdbcDriverInfoMap.isEmpty()) {
                for (JdbcDriverInfo jdbcDriverInfo : loadDriverInfoFromResource()) {
                    jdbcDriverInfoMap.put(jdbcDriverInfo.getDbType(), jdbcDriverInfo);
                }
            }
            return jdbcDriverInfoMap.get(dbType);
        }

        private static List<JdbcDriverInfo> loadDriverInfoFromResource() {

            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.setPropertyNamingStrategy(PropertyNamingStrategy.KEBAB_CASE);
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            //Build in database types
            Map<String, Map<String, String>> buildIn = loadYml(JDBC_DRIVER_BUILD_IN);
            // user ext database types
            Map<String, Map<String, String>> extDrivers = loadYml(JDBC_DRIVER_EXT);
            if(extDrivers == null){
                extDrivers = loadYml(new File(StringUtil.concatPath(System.getProperty("user.dir"), JDBC_DRIVER_EXT)));
            }
            if (!CollectionUtils.isEmpty(extDrivers)) {
                for (String key : extDrivers.keySet()) {
                    Map<String, String> driver = buildIn.get(key);
                    if (driver == null) {
                        buildIn.put(key, extDrivers.get(key));
                    } else {
                        driver.putAll(extDrivers.get(key));
                    }
                }
            }

            return buildIn.entrySet().stream().map(entry -> {
                try {
                    JdbcDriverInfo jdbcDriverInfo = objectMapper.convertValue(entry.getValue(), JdbcDriverInfo.class);
                    if (StringUtils.isBlank(jdbcDriverInfo.getAdapterClass())) {
                        jdbcDriverInfo.setAdapterClass(DEFAULT_ADAPTER);
                    }
                    // default to quote all identifiers ,  for support special column names and most databases
                    if (jdbcDriverInfo.getQuoteIdentifiers() == null) {
                        jdbcDriverInfo.setQuoteIdentifiers(true);
                    }
                    jdbcDriverInfo.setDbType(jdbcDriverInfo.getDbType().toUpperCase());
                    return jdbcDriverInfo;
                } catch (Exception e) {
                    log.error("DbType " + entry.getKey() + " driver read Exception", e);
                }
                return null;
            }).filter(Objects::nonNull).sorted(Comparator.comparing(JdbcDriverInfo::getDbType)).collect(Collectors.toList());
        }

        private static Map<String, Map<String, String>> loadYml(String file) {
            ClassLoader classLoader = ProviderFactory.class.getClassLoader();
            try (InputStream inputStream = classLoader.getResourceAsStream(file)) {
                Assert.notNull(inputStream, "config file read Exception");
                Yaml yaml = new Yaml();
                return yaml.loadAs(inputStream, HashMap.class);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage());
            }
        }

        private static Map<String, Map<String, String>> loadYml(File file) {
            try (InputStream inputStream = new FileInputStream(file)) {
                Yaml yaml = new Yaml();
                return yaml.loadAs(inputStream, HashMap.class);
            } catch (Exception e) {
                throw new BusinessException(e.getMessage());
            }
        }

    }

    public void resetSource(DataProviderSource source) {
        try {
            JdbcDataProviderAdapter adapter = cachedProviders.remove(source.getSourceId());
            if (adapter != null) {
                adapter.close();
            }
            log.info("jdbc source '{}-{}' updated, source has been reset", source.getSourceId(), source.getName());
        } catch (Exception e) {
            log.error("source reset error.", e);
        }
    }
}
