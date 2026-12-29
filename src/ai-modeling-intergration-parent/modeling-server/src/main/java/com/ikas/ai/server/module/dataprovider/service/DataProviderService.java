package com.ikas.ai.server.module.dataprovider.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.server.module.dataprovider.base.AutoCloseBean;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

public abstract class DataProviderService extends AutoCloseBean {

    static ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public DataProviderInfo getBaseInfo() throws IOException {
        DataProviderConfigTemplate template = getConfigTemplate();
        DataProviderInfo dataProviderInfo = new DataProviderInfo();
        dataProviderInfo.setName(template.getName());
        dataProviderInfo.setType(template.getType());
        return dataProviderInfo;
    }

    /**
     * 测试DataProvider的连接。连接成功返回true，否则返回false。
     * <p>
     * Test the connection to the data source.Returns true on success of the connection or false on failure.
     *
     * @param source 一个Json字符串
     * @return Returns true on success of the connection or false on failure.
     */
    public abstract Object test(DataProviderSource source) throws Exception;

    public abstract Set<String> readAllDatabases(DataProviderSource source) throws SQLException;

    public abstract Set<String> readTables(DataProviderSource source, String database) throws SQLException;

    public abstract Set<Column> readTableColumns(DataProviderSource source, String schema, String table) throws SQLException;

    /**
     * 读取DataProvider的配置模板，配置模板的信息是创建这个DataProvider实例时所需的信息。
     * <p>
     * Read the configuration template of the DataProviderService. The configuration template information is needed to create the instance of the DataProviderService.
     * This template is configured by the DataProviderService according to the information it needs and stored in JSON format.The default save path is classpath:/data-provider.json
     *
     * @return 配置模板
     * @throws IOException 配置文件不存在或格式错误时抛出异常
     */
    public DataProviderConfigTemplate getConfigTemplate() throws IOException {
        ClassLoader classLoader = getClass().getClassLoader();
        try (InputStream resourceAsStream = classLoader.getResourceAsStream(getConfigFile())) {
            return MAPPER.readValue(resourceAsStream, DataProviderConfigTemplate.class);
        }
    }

    public abstract String getConfigDisplayName(String name);

    public abstract String getConfigDescription(String name);

    public abstract String getQueryKey(DataProviderSource config, QueryScript script, ExecuteParam executeParam) throws Exception;

    public abstract Dataframe execute(DataProviderSource config, QueryScript script, ExecuteParam executeParam) throws Exception;

    /**
     * 返回DataProvider的type，type的值由实现者定义。
     * 这个type值作为DataProvider的唯一标识，必须是全局唯一的。
     * <p>
     * Returns the dataProvider's type.The value of type is defined by the implementation.
     * This type, as the unique identifier of the DataProviderService, must be globally unique.
     *
     * @return dataProvider's type
     */
    public String getType() throws IOException {
        return getBaseInfo().getType();
    }

    public String getConfigFile() {
        return "config/jdbc-data-provider.json";
    }
    @Override
    public int timeoutMillis() {
        return Integer.MAX_VALUE;
    }


    /**
     * 已支持的标准函数
     *
     * @return 支持的函数名称列表
     */
    public Set<StdSqlOperator> supportedStdFunctions(DataProviderSource source) {
        return Collections.emptySet();
    }

    public abstract boolean validateFunction(DataProviderSource source, String snippet);

    /**
     * 数据源被修改，重置数据源缓存
     *
     * @param source
     */
    public void resetSource(DataProviderSource source) {
    }

    public abstract Map<String, Column> parseSchema(String str);
}