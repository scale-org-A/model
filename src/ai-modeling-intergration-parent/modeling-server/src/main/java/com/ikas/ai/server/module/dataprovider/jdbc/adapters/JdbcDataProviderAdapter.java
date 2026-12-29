package com.ikas.ai.server.module.dataprovider.jdbc.adapters;

import com.ikas.ai.common.dataprovider.calcite.dialect.CustomSqlDialect;
import com.ikas.ai.common.dataprovider.calcite.dialect.FetchAndOffsetSupport;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.jdbc.DataTypeUtils;
import com.ikas.ai.common.dataprovider.jdbc.JdbcDriverInfo;
import com.ikas.ai.common.dataprovider.jdbc.JdbcProperties;
import com.ikas.ai.common.dataprovider.jdbc.SqlScriptRender;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.dataprovider.utils.BeanUtils;
import com.ikas.ai.common.dataprovider.utils.ReflectUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.dataprovider.exception.Exceptions;
import com.ikas.ai.server.module.dataprovider.jdbc.DataSourceFactory;
import com.ikas.ai.server.module.dataprovider.jdbc.DataSourceFactoryDruidImpl;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.avatica.util.Casing;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import javax.sql.DataSource;
import java.io.Closeable;
import java.lang.reflect.Constructor;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

@SuppressWarnings("Duplicates")
@Slf4j
@Setter
@Getter
public class JdbcDataProviderAdapter implements Closeable {

    private static final String SQL_DIALECT_PACKAGE = "com.ikas.ai.common.dataprovider.calcite.dialect";

    protected static final String COUNT_SQL = "SELECT COUNT(*) FROM (%s) V_T";

    protected static final String PKTABLE_CAT = "PKTABLE_CAT";

    protected static final String PKTABLE_NAME = "PKTABLE_NAME";

    protected static final String PKCOLUMN_NAME = "PKCOLUMN_NAME";

    protected static final String FKCOLUMN_NAME = "FKCOLUMN_NAME";

    protected DataSource dataSource;

    protected DataProviderSource source;

    protected JdbcProperties jdbcProperties;

    protected JdbcDriverInfo driverInfo;

    protected boolean init;

    protected SqlDialect sqlDialect;

    public void init(DataProviderSource source, JdbcProperties jdbcProperties, JdbcDriverInfo driverInfo) {
        try {
            this.source = source;
            this.jdbcProperties = jdbcProperties;
            this.driverInfo = driverInfo;
            this.dataSource = getDataSourceFactory().createDataSource(jdbcProperties);
        } catch (Exception e) {
            log.error("data provider init error", e);
            Exceptions.e(e);
        }
        this.init = true;
    }

    private DataSourceFactory<? extends DataSource> getDataSourceFactory() {
        return new DataSourceFactoryDruidImpl();
    }

    public boolean test(JdbcProperties properties) {
        BeanUtils.validate(properties);
        try {
            Class.forName(properties.getDriverClass());
        } catch (ClassNotFoundException e) {
            String errMsg = "Driver class not found " + properties.getDriverClass();
            log.error(errMsg, e);
            Exceptions.e(e);
        }
        try {
            DriverManager.getConnection(properties.getUrl(), properties.getUser(), properties.getPassword());
        } catch (SQLException sqlException) {
            Exceptions.e(sqlException);
        }
        return true;
    }

    public Set<String> readAllDatabases() throws SQLException {
        Set<String> databases = new HashSet<>();
        try (Connection conn = getConn()) {
            DatabaseMetaData metaData = conn.getMetaData();
            boolean isCatalog = isReadFromCatalog(conn);
            ResultSet rs = null;
            if (isCatalog) {
                rs = metaData.getCatalogs();
            } else {
                rs = metaData.getSchemas();
                log.info("Database 'catalogs' is empty, get databases with 'schemas'");
            }

            String currDatabase = readCurrDatabase(conn, isCatalog);
            if (StringUtils.isNotBlank(currDatabase)) {
                return Collections.singleton(currDatabase);
            }

            while (rs.next()) {
                String database = rs.getString(1);
                databases.add(database);
            }
            return databases;
        }
    }

    protected String readCurrDatabase(Connection conn, boolean isCatalog) throws SQLException {
        return isCatalog ? conn.getCatalog() : conn.getSchema();
    }

    public Set<String> readAllTables(String database) throws SQLException {
        try (Connection conn = getConn()) {
            Set<String> tables = new HashSet<>();
            DatabaseMetaData metadata = conn.getMetaData();
            String catalog = null;
            String schema = null;
            if (isReadFromCatalog(conn)) {
                catalog = database;
                schema = conn.getSchema();
            } else {
                schema = database;
            }
            try (ResultSet rs = metadata.getTables(catalog, schema, "%", new String[]{"TABLE", "VIEW"})) {
                while (rs.next()) {
                    String tableName = rs.getString(3);
                    tables.add(tableName);
                }
            }
            return tables;
        }
    }

    protected boolean isReadFromCatalog(Connection conn) throws SQLException {
        return conn.getMetaData().getCatalogs().next();
    }

    public Set<Column> readTableColumn(String database, String table) throws SQLException {
        try (Connection conn = getConn()) {
            Set<Column> columnSet = new HashSet<>();
            DatabaseMetaData metadata = conn.getMetaData();
            Map<String, List<ForeignKey>> importedKeys = getImportedKeys(metadata, database, table);
            try (ResultSet columns = metadata.getColumns(database, null, table, null)) {
                while (columns.next()) {
                    Column column = readTableColumn(columns);
                    column.setForeignKeys(importedKeys.get(column.columnKey()));
                    columnSet.add(column);
                }
            }
            return columnSet;
        }
    }

    public String getQueryKey(QueryScript script, ExecuteParam executeParam) throws SqlParseException {
        SqlScriptRender render = new SqlScriptRender(script, executeParam, getSqlDialect(), jdbcProperties.isEnableSpecialSql(), driverInfo.getQuoteIdentifiers());
        String str = render.render(true, supportPaging());
        return "Q" + DigestUtils.md5Hex(str);
    }

    protected Column readTableColumn(ResultSet columnMetadata) throws SQLException {
        Column column = new Column();
        column.setName(columnMetadata.getString(4));
        column.setType(DataTypeUtils.jdbcType2DataType(columnMetadata.getInt(5)));
        return column;
    }

    /**
     * 获取表的外键关系
     */
    protected Map<String, List<ForeignKey>> getImportedKeys(DatabaseMetaData metadata, String database, String table) throws SQLException {
        HashMap<String, List<ForeignKey>> keyMap = new HashMap<>();
        try (ResultSet importedKeys = metadata.getImportedKeys(database, null, table)) {
            while (importedKeys.next()) {
                ForeignKey foreignKey = new ForeignKey();
                foreignKey.setDatabase(importedKeys.getString(PKTABLE_CAT));
                foreignKey.setTable(importedKeys.getString(PKTABLE_NAME));
                foreignKey.setColumn(importedKeys.getString(PKCOLUMN_NAME));
                keyMap.computeIfAbsent(importedKeys.getString(FKCOLUMN_NAME), key -> new ArrayList<>()).add(foreignKey);
            }
        } catch (SQLFeatureNotSupportedException e) {
            log.warn(e.getMessage());
        }
        return keyMap;
    }

    /**
     * 直接执行，返回所有数据，用于支持已经支持分页的数据库，或者不需要分页的查询。
     *
     * @param sql 直接提交至数据源执行的SQL，通常已经包含了分页
     * @return 全量数据
     * @throws SQLException SQL执行异常
     */
    protected Dataframe execute(String sql) throws SQLException {
        try (Connection conn = getConn()) {
            try (Statement statement = conn.createStatement()) {
                try (ResultSet rs = statement.executeQuery(sql)) {
                    return parseResultSet(rs);
                }
            }
        }
    }

    /**
     * 用于未支持SQL分页的数据库，使用通用的分页方案进行分页。
     *
     * @param selectSql 提交至数据源执行的SQL
     * @param pageInfo  需要执行的分页信息
     * @return 分页后的数据
     * @throws SQLException SQL执行异常
     */
    protected Dataframe execute(String selectSql, PageInfo pageInfo) throws SQLException {
        Dataframe dataframe;
        try (Connection connection = this.getConn()){
            try (Statement statement = connection.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY)) {
                statement.setFetchSize((int) Math.min(pageInfo.getPageSize(), 10_000));
                try (ResultSet resultSet = statement.executeQuery(selectSql)) {
                    try {
                        resultSet.absolute((int) Math.min(pageInfo.getTotal(), (pageInfo.getPageNum() - 1) * pageInfo.getPageSize()));
                    } catch (Exception e) {
                        int count = 0;
                        while (count < (pageInfo.getPageNum() - 1) * pageInfo.getPageSize() && resultSet.next()) {
                            count++;
                        }
                    }
                    dataframe = parseResultSet(resultSet, pageInfo.getPageSize());
                    return dataframe;
                }
            }
        }
    }

    /**
     * 单独执行一次查询获取总数据量，用于分页
     *
     * @param sql 不包含分页的SQL
     * @return 总记录数
     */
    public int executeCountSql(String sql) throws SQLException {
        try (Connection connection = getConn()) {
            PreparedStatement preparedStatement = connection.prepareStatement(String.format(COUNT_SQL, sql));
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    protected Connection getConn() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void close() {
        if (dataSource == null) {
            return;
        }
        getDataSourceFactory().destroy(dataSource);
    }

    public boolean supportPaging() {
        return driverInfo.supportSqlLimit() || (sqlDialect instanceof FetchAndOffsetSupport);
    }

    public SqlDialect getSqlDialect() {

        if (sqlDialect != null) {
            return sqlDialect;
        }
        if (StringUtils.isNotBlank(driverInfo.getSqlDialect())) {
            try {
                Class<?> clz = Class.forName(driverInfo.getSqlDialect());
                Class<?> superclass = clz.getSuperclass();
                if (superclass.equals(CustomSqlDialect.class)) {
                    Constructor<?> constructor = clz.getConstructor(JdbcDriverInfo.class);
                    sqlDialect = (CustomSqlDialect) constructor.newInstance(driverInfo);
                } else {
                    sqlDialect = (SqlDialect) clz.newInstance();
                }
            } catch (Exception ignored) {
                log.warn("Sql dialect " + driverInfo.getSqlDialect() + " not found, use default sql dialect");
            }
        }
        if (sqlDialect == null) {
            try {
                sqlDialect = getDefaultSqlDialect(driverInfo);
            } catch (Exception ignored) {
                log.warn("DBType " + driverInfo.getDbType() + " mismatched, use custom sql dialect");
                sqlDialect = new CustomSqlDialect(driverInfo);
            }
        }
        configSqlDialect(sqlDialect, driverInfo);
        return sqlDialect;
    }

    protected void configSqlDialect(SqlDialect sqlDialect, JdbcDriverInfo driverInfo) {
        try {
            Map<String, Object> fieldValues = new HashMap<>();
            // set identifierQuote
            if (StringUtils.isNotBlank(driverInfo.getIdentifierQuote())) {
                fieldValues.put("identifierQuoteString", driverInfo.getIdentifierQuote());
                fieldValues.put("identifierEndQuoteString", driverInfo.getIdentifierQuote());
                fieldValues.put("identifierEscapedQuote", driverInfo.getIdentifierQuote() + driverInfo.getIdentifierQuote());
            }
            if (StringUtils.isNotBlank(driverInfo.getIdentifierEndQuote())) {
                fieldValues.put("identifierEndQuoteString", driverInfo.getIdentifierEndQuote());
                fieldValues.put("identifierEscapedQuote", driverInfo.getIdentifierEndQuote() + driverInfo.getIdentifierEndQuote());
            }
            if (StringUtils.isNotBlank(driverInfo.getIdentifierEscapedQuote())) {
                fieldValues.put("identifierEscapedQuote", driverInfo.getIdentifierEscapedQuote());
            }
            // set default casing UNCHANGED
            fieldValues.put("unquotedCasing", Casing.UNCHANGED);
            fieldValues.put("quotedCasing", Casing.UNCHANGED);

            //set values
            for (Map.Entry<String, Object> entry : fieldValues.entrySet()) {
                ReflectUtils.setFiledValue(sqlDialect, entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            log.warn("sql dialect config error for " + driverInfo.getSqlDialect());
        }
    }

    protected SqlDialect getDefaultSqlDialect(JdbcDriverInfo driverInfo) throws Exception {
        sqlDialect = SqlDialect.DatabaseProduct.valueOf(driverInfo.getDbType().toUpperCase()).getDialect();
        Class<? extends SqlDialect> dialectClass = sqlDialect.getClass();
        ClassPool classPool = ClassPool.getDefault();
        CtClass superClass = classPool.get(dialectClass.getName());
        CtClass ctClass = classPool.makeClass(dialectClass.getName().toLowerCase(Locale.ROOT) + ".Proxy", superClass);
        if (driverInfo.supportSqlLimit()) {
            ctClass.addMethod(CtMethod.make("    public void unparseOffsetFetch(org.apache.calcite.sql.SqlWriter writer, org.apache.calcite.sql.SqlNode offset, org.apache.calcite.sql.SqlNode fetch) {\n" +
                    "        unparseFetchUsingLimit(writer, offset, fetch);\n" +
                    "    }", ctClass));
        }
        Class<?> aClass = ctClass.toClass();
        Constructor<?> constructor = aClass.getConstructor(SqlDialect.Context.class);
        SqlDialect.Context context = ReflectUtils.getFieldValue(dialectClass, "DEFAULT_CONTEXT");
        return (SqlDialect) constructor.newInstance(context);
    }

    protected Dataframe parseResultSet(ResultSet rs) throws SQLException {
        return parseResultSet(rs, Long.MAX_VALUE);
    }

    protected Dataframe parseResultSet(ResultSet rs, long count) throws SQLException {
        Dataframe dataframe = new Dataframe();
        LinkedList<Column> columns = this.getColumns(rs);
        LinkedList<List<Object>> rows = new LinkedList<>();
        int c = 0;
        while (rs.next()) {
            LinkedList<Object> row = new LinkedList<>();
            rows.add(row);
            for (int i = 1; i < columns.size() + 1; i++) {
                row.add(getObjFromResultSet(rs, i));
            }
            c++;
            if (c >= count) {
                break;
            }
        }
        dataframe.setColumns(columns);
        dataframe.setRows(rows);
        return dataframe;
    }

    protected LinkedList<Column> getColumns(ResultSet rs) throws SQLException {
        LinkedList<Column> columns = new LinkedList<>();
        ResultSetMetaData metaData = rs.getMetaData();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            int columnType = metaData.getColumnType(i);
            String columnName = metaData.getColumnLabel(i);
            ValueType valueType = DataTypeUtils.jdbcType2DataType(columnType);
            columns.add(Column.of(valueType, columnName));
        }
        return columns;
    }

    /**
     * 在数据源执行，组装完整SQL，提交至数据源执行
     */
    public Dataframe executeOnSource(QueryScript script, ExecuteParam executeParam) throws Exception {

        Dataframe dataframe;
        String sql;

        SqlScriptRender render = new SqlScriptRender(script
                , executeParam
                , getSqlDialect()
                , jdbcProperties.isEnableSpecialSql()
                , driverInfo.getQuoteIdentifiers());
        sql = render.render(true, supportPaging());
        log.debug(sql);
        if(supportPaging()){
            dataframe =  execute(sql);
        } else {
            dataframe =  execute(sql, executeParam.getPageInfo());
        }
        // fix page info
        PageInfo pageInfo = executeParam.getPageInfo();
        if (pageInfo != null) {
            if(pageInfo.getPageNum() < 1){
                throw new BusinessException("页码pageNum参数错误，起始页需从1开始");
            }
            int total = executeCountSql(render.render(true, false));
            if(pageInfo.isCountTotal()) {
                pageInfo.setTotal(total);
                dataframe.setPageInfo(pageInfo);
            }
        }
        dataframe.setScript(sql);
        return dataframe;
    }

    protected Object getObjFromResultSet(ResultSet rs, int columnIndex) throws SQLException {
        Object obj = rs.getObject(columnIndex);
        if (obj instanceof Boolean) {
            obj = rs.getObject(columnIndex).toString();
        } else if (obj instanceof LocalDateTime) {
            obj = rs.getTimestamp(columnIndex);
        }
        return obj;
    }




}