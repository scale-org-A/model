package com.ikas.ai.resourcecenter.module.datasource.service;

import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.dto.DbQueryDataDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.ShareTokenDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.SupportedFunctionDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.dataprovider.enums.StdSqlOperatorEnum;
import com.ikas.dataprovider.model.*;
import com.ikas.dataprovider.model.params.ViewExecuteParam;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public interface DataProviderService {


    List<DataProviderInfo> getSupportedDataProviders();

    DataProviderConfigTemplate getSourceConfigTemplate(String type) throws IOException;

    Object testConnection(DataProviderSource source) throws Exception;

    Object testJDBCConnection(DataProviderSource source) throws Exception;

    Set<String> readAllCatalogs(Long sourceId) throws SQLException;

    Set<String> readAllCatalogs(DataSource dataSource) throws SQLException;

    Set<String> readAllDatabases(TestExecuteParamDTO dto) throws SQLException;

    Set<String> readAllDatabases(String sourceId) throws SQLException;

    Set<String> readAllDatabases(DataSource dataSource) throws SQLException;

    Set<String> readTables(TestExecuteParamDTO dto) throws SQLException;

    Set<String> readTables(String sourceId, String database) throws SQLException;

    Set<String> readTables(DataSource dataSource, String database) throws SQLException;

    Set<Column> readTableColumns(TestExecuteParamDTO dto) throws SQLException;

    Set<Column> readTableColumns(String sourceId, String schema, String table) throws SQLException;

    Dataframe testExecute(TestExecuteParamDTO testExecuteParamDTO) throws Exception;

    Dataframe execute(String username, ViewExecuteParam viewExecuteParam) throws Exception;

    Dataframe execute(String username, ViewExecuteParam viewExecuteParam, boolean checkViewPermission) throws Exception;

    Set<StdSqlOperatorEnum> supportedStdFunctions(String sourceId);

    boolean validateFunction(String sourceId, String snippet);

    String decryptValue(String value);

    void updateSource(DataSource source);

    DataProviderSource  parseDataProviderConfig(DataSource source);

    Dataframe shareExecute(String username, ShareTokenDTO shareTokenDTO, ViewExecuteParam executeParam) throws Exception;

    void enable(String sourceId);

    void enableByView(String viewId);

    SupportedFunctionDTO supportedStdFunctionList(String sourceId);

    Set<String> readTablesFilter(String database, DataSource source, SysUser user) throws SQLException;

    DataSource passwordHandle(DataSource source);

    Dataframe queryData(Long datasourceId, DbQueryDataDTO dbQueryDataDTO);

    Set<String> readSchemas(TestExecuteParamDTO dto);
}
