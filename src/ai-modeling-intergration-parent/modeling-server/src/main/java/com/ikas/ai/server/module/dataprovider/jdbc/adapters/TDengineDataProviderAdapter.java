

package com.ikas.ai.server.module.dataprovider.jdbc.adapters;

import cn.hutool.core.util.ObjectUtil;
import com.ikas.ai.common.dataprovider.jdbc.JdbcDriverInfo;
import com.ikas.ai.common.dataprovider.jdbc.JdbcProperties;
import com.ikas.ai.common.dataprovider.jdbc.SqlScriptRender;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.dataprovider.utils.BeanUtils;
import com.ikas.ai.server.module.dataprovider.exception.Exceptions;
import com.taosdata.jdbc.TSDBDriver;
import com.taosdata.jdbc.rs.RestfulDriver;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.sql.*;
import java.util.*;


/**
 * TDengine3.x时序数据库适配器
 * @author dbh
 */
@Slf4j
public class TDengineDataProviderAdapter extends JdbcDataProviderAdapter {

    private static final String TDENGINE3 = "TDENGINE3";

    private static final String DB_TYPE = "dbType";

    private static final String USER = "user";

    private static final String PASSWORD = "password";

    private static final String URL = "url";

    private static final String DRIVER_CLASS = "driverClass";


    @Override
    public void init(DataProviderSource source, JdbcProperties jdbcProperties, JdbcDriverInfo driverInfo) {
        this.jdbcProperties = jdbcProperties;
        this.driverInfo = driverInfo;
        this.source = source;
    }

    /**
     * 初始化数据库连接池
     * @throws SQLException
     */
    private Connection getConnection() throws SQLException{
        Properties properties = Optional.ofNullable(jdbcProperties.getProperties()).orElse(new Properties());
        properties.setProperty(TSDBDriver.PROPERTY_KEY_USER,jdbcProperties.getUser());
        properties.setProperty(TSDBDriver.PROPERTY_KEY_PASSWORD, jdbcProperties.getPassword());
        properties.setProperty(TSDBDriver.PROPERTY_KEY_BATCH_LOAD, "true");
        properties.setProperty(TSDBDriver.PROPERTY_KEY_BATCH_ERROR_IGNORE, "true");
        properties.setProperty(TSDBDriver.PROPERTY_KEY_BATCH_LOAD, "false");

        RestfulDriver driver = new RestfulDriver();
        Connection connection = driver.connect(jdbcProperties.getUrl(), properties);
        return connection;
    }

    @Override
    public Dataframe executeOnSource(QueryScript script, ExecuteParam executeParam) throws Exception {
        String sql;
        Dataframe dataframe;
        SqlScriptRender render = new SqlScriptRender(script
                , executeParam
                , getSqlDialect()
                , jdbcProperties.isEnableSpecialSql()
                , driverInfo.getQuoteIdentifiers());
        sql = render.render(true, supportPaging());
        log.debug(sql);
        if(supportPaging()){
            dataframe = executeOnTDengine(source, sql);
        } else {
            dataframe =  execute(sql, executeParam.getPageInfo());
        }
        // fix page info
        PageInfo pageInfo = executeParam.getPageInfo();
        if (pageInfo != null && pageInfo.isCountTotal()) {
            int total = this.executeCountSql(render.render(true, false));
            pageInfo.setTotal(total);
            dataframe.setPageInfo(pageInfo);
        }
        dataframe.setScript(sql);
        return dataframe;
    }


    protected Dataframe executeOnTDengine(DataProviderSource source, String sql) throws SQLException {
        if(sql.indexOf("AS") != -1) {
            sql = sql.replace("AS", " ");
        }
        //去掉表的别名，td时序数据库不支持
        if(sql.indexOf("`DATART_VTABLE`") != -1){
            sql = sql.replace("`DATART_VTABLE`.", " ");
        }
        Connection conn = null;
        try {
            conn = this.getConnection();
            try (Statement statement = conn.createStatement()) {
                try (ResultSet rs = statement.executeQuery(sql)) {
                    return parseResultSet(rs);
                }
            }
        } catch (SQLException e){
            Exceptions.e(e);
        } finally {
            if(conn != null){
                conn.close();
            }
        }
        return new Dataframe();
    }

    @Override
    public int executeCountSql(String sql) throws SQLException {
        if(sql.indexOf("AS") != -1) {
            sql = sql.replace("AS", " ");
        }
        //去掉表的别名，td时序数据库不支持
        if(sql.indexOf("`DATART_VTABLE`") != -1){
            sql = sql.replace("`DATART_VTABLE`.", " ");
        }
        Connection conn = null;
        try {
            conn = this.getConnection();
            PreparedStatement preparedStatement = conn.prepareStatement(String.format(COUNT_SQL, sql));
            ResultSet resultSet = preparedStatement.executeQuery();
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException e){
            Exceptions.e(e);
        } finally {
            if(conn!=null){
                conn.close();
            }
        }
        return 0;
    }


    /**
     * 重写数据库方法
     * @param jdbcProperties
     * @return
     */
    @Override
    public boolean test(JdbcProperties jdbcProperties) {
        BeanUtils.validate(jdbcProperties);
        Connection connection = null;
        try {
            connection = this.getConnection();
            return ObjectUtil.isNotNull(connection);
        } catch (SQLException sqlException) {
            Exceptions.e(sqlException);
        } finally {
            if(connection != null){
                try {
                    connection.close();
                }catch (SQLException ex){
                    Exceptions.e(ex);
                }
            }
        }
        return false;
    }

    /**
     * 查询所有数据库名称列表
     * @return
     * @throws SQLException
     */
    public Set<String> readAllDatabases(DataProviderSource source) throws SQLException {
        Connection connection = null;
        Set<String> catalogs = new HashSet<>();
        try {
            Object url = Optional.ofNullable(source.getProperties()).orElse(new HashMap<>()).get(URL);
            Properties properties = parseUrl((String) url, null);
            connection =  this.getConnection();
            String catalog = connection.getCatalog();
            if (StringUtils.isNotBlank(catalog)) {
                return Collections.singleton(catalog);
            }
            String dbName = properties.getProperty(TSDBDriver.PROPERTY_KEY_DBNAME);
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet rs = metadata.getCatalogs()) {
                while (rs.next()) {
                    String catalogName = rs.getString(1);
                    if(dbName.equalsIgnoreCase(catalogName)) {
                        catalogs.add(catalogName);
                    }
                }
            }
        } catch (Exception e){
            e.printStackTrace();
        } finally{
            if(connection != null) {
                connection.close();
            }
        }
        return catalogs;
    }

    public Set<String> readAllTables(DataProviderSource source,String database) throws SQLException {
        Set<String> tables = new HashSet<>();
        Connection connection = null;
        try {
            connection =  this.getConnection();
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet rs = metadata.getTables(database, connection.getSchema(), "%", new String[]{"TABLE", "VIEW"})) {
                while (rs.next()) {
                    String tableName = rs.getString(3);
                    tables.add(tableName);
                }
            }
        } catch (Exception e){
            e.printStackTrace();
        } finally {
            if(connection != null) {
                connection.close();
            }
        }
        return tables;
    }

    public Set<Column> readTableColumn(DataProviderSource source, String database, String table) throws SQLException {
        Connection conn = null;
        Set<Column> columnSet = new HashSet<>();
        try {
            conn = this.getConnection();
            DatabaseMetaData metadata = conn.getMetaData();
            Map<String, List<ForeignKey>> importedKeys = super.getImportedKeys(metadata, database, table);
            try (ResultSet columns = metadata.getColumns(database, null, table, null)) {
                while (columns.next()) {
                    Column column = readTableColumn(columns);
                    column.setForeignKeys(importedKeys.get(column.getName()));
                    columnSet.add(column);
                }
            }
        } catch (SQLException e){
            Exceptions.e(e);
        } finally {
            if(conn!=null){
                conn.close();
            }
        }
        return columnSet;
    }


    public static Properties parseUrl(String url, Properties defaults) {
        Properties urlProps = (defaults != null) ? defaults : new Properties();
        if (StringUtils.isEmpty(url)) {
            return urlProps;
        }

        // parse properties in url
        int beginningOfSlashes = url.indexOf("//");
        int index = url.indexOf("?");
        if (index != -1) {
            String paramString = url.substring(index + 1);
            url = url.substring(0, index);
            StringTokenizer queryParams = new StringTokenizer(paramString, "&");
            while (queryParams.hasMoreElements()) {
                String parameterValuePair = queryParams.nextToken();
                int indexOfEqual = parameterValuePair.indexOf("=");
                String parameter = null;
                String value = null;
                if (indexOfEqual != -1) {
                    parameter = parameterValuePair.substring(0, indexOfEqual);
                    if (indexOfEqual + 1 < parameterValuePair.length()) {
                        value = parameterValuePair.substring(indexOfEqual + 1);
                    }
                }
                if (value != null && value.length() > 0 && parameter.length() > 0) {
                    urlProps.setProperty(parameter, value);
                }
            }
        }

        // parse Product Name
        String dbProductName = url.substring(0, beginningOfSlashes);
        dbProductName = dbProductName.substring(dbProductName.indexOf(":") + 1);
        dbProductName = dbProductName.substring(0, dbProductName.indexOf(":"));
        urlProps.setProperty(TSDBDriver.PROPERTY_KEY_PRODUCT_NAME, dbProductName);
        // parse dbname
        url = url.substring(beginningOfSlashes + 2);
        int indexOfSlash = url.indexOf("/");
        if (indexOfSlash != -1) {
            if (indexOfSlash + 1 < url.length()) {
                urlProps.setProperty(TSDBDriver.PROPERTY_KEY_DBNAME, url.substring(indexOfSlash + 1).toLowerCase());
            }
            url = url.substring(0, indexOfSlash);
        }
        // parse port
        int indexOfColon = url.indexOf(":");
        if (indexOfColon != -1) {
            if (indexOfColon + 1 < url.length()) {
                urlProps.setProperty(TSDBDriver.PROPERTY_KEY_PORT, url.substring(indexOfColon + 1));
            }
            url = url.substring(0, indexOfColon);
        }
        // parse host
        if (url.length() > 0 && url.trim().length() > 0) {
            urlProps.setProperty(TSDBDriver.PROPERTY_KEY_HOST, url);
        }
        return urlProps;
    }

}
