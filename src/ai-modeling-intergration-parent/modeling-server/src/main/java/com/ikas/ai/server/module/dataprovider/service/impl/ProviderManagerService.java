
package com.ikas.ai.server.module.dataprovider.service.impl;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.dataprovider.optimize.DataProviderExecuteOptimizer;
import com.ikas.ai.server.module.dataprovider.service.DataProviderService;
import com.ikas.ai.server.module.dataprovider.exception.Exceptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProviderManagerService extends DataProviderExecuteOptimizer {

    private static final String[] INT_TYPE = new String[]{"Int8","Int16","Int32","Int64", "Nullable(Int8)","Nullable(Int16)","Nullable(Int32)","Nullable(Int64)"};
    private static final String[] UINT_TYPE = new String[]{"UInt8","UInt16","UInt32","UInt64","Nullable(UInt8)","Nullable(UInt16)","Nullable(UInt32)","Nullable(UInt64)"};
    private static final String[] FLOAT_TYPE = new String[]{"Float32","Float64","Nullable(Float32)","Nullable(Float64)"};
    private static final String[] BOOLEAN_TYPE = new String[]{"UInt8","Nullable(UInt8)"};
    private static final String DECIMAL_TYPE = "Decimal";
    private static final String[] STR_TYPE = new String[]{"String","FixedString","UUID","Nullable(String)","Nullable(FixedString)","Nullable(UUID)"};
    private static final String[] DATE_TYPE = new String[]{"DateTime","DateTime64","Date", "Nullable(DateTime)","Nullable(DateTime64)","Nullable(Date)"};
    private static final String[] DEC_TYPE = new String[]{"Decimal32","Decimal64","Decimal128","Nullable(Decimal32)","Nullable(Decimal64)","Nullable(Decimal128)"};


    @Resource
    private ClickHouseService clickHouseService;



    private static final Map<String, DataProviderService> cachedDataProviders = new ConcurrentHashMap<>();

    public Map<String, DataProviderService> getDataProviders() {
        if (cachedDataProviders.isEmpty()) {
            synchronized (ProviderManagerService.class) {
                if (cachedDataProviders.isEmpty()) {
                    ServiceLoader<DataProviderService> load = ServiceLoader.load(DataProviderService.class);
                    for (DataProviderService dataProviderService : load) {
                        try {
                            cachedDataProviders.put(dataProviderService.getType(), dataProviderService);
                        } catch (IOException e) {
                            log.error("message : ", e);
                        }
                    }
                }
            }
        }
        return cachedDataProviders;
    }

    public List<DataProviderInfo> getSupportedDataProviders() {
        ArrayList<DataProviderInfo> providerInfos = new ArrayList<>();
        for (DataProviderService dataProviderService : getDataProviders().values()) {
            try {
                providerInfos.add(dataProviderService.getBaseInfo());
            } catch (IOException e) {
                log.error("DataProviderService init error {" + dataProviderService.getClass().getName() + "}", e);
            }
        }
        return providerInfos;
    }

    public DataProviderConfigTemplate getSourceConfigTemplate(String type) throws IOException {
        DataProviderService providerService = getDataProviderService(type);
        DataProviderConfigTemplate configTemplate = providerService.getConfigTemplate();
        if (!CollectionUtils.isEmpty(configTemplate.getAttributes())) {
            for (DataProviderConfigTemplate.Attribute attribute : configTemplate.getAttributes()) {
                attribute.setDisplayName(providerService.getConfigDisplayName(attribute.getName()));
                attribute.setDescription(providerService.getConfigDescription(attribute.getName()));
                if (!CollectionUtils.isEmpty(attribute.getChildren())) {
                    for (DataProviderConfigTemplate.Attribute child : attribute.getChildren()) {
                        child.setDisplayName(providerService.getConfigDisplayName(child.getName()));
                        child.setDescription(providerService.getConfigDescription(child.getName()));
                    }
                }
            }
        }
        return configTemplate;
    }

    public Object testConnection(DataProviderSource source) throws Exception {
        DataProviderService dataProviderService = getDataProviderService(source.getType());
        return dataProviderService.test(source);
    }

    public Set<String> readAllDatabases(DataProviderSource source) throws SQLException {
        return getDataProviderService(source.getType()).readAllDatabases(source);
    }

    public Set<String> readTables(DataProviderSource source, String database) throws SQLException {
        return getDataProviderService(source.getType()).readTables(source, database);
    }

    public Set<Column> readTableColumns(DataProviderSource source, String database, String table) throws SQLException {
        return getDataProviderService(source.getType()).readTableColumns(source, database, table);
    }

    @Override
    public List<Column> readCKTableColumns(String tableName) {
        boolean existsTable = clickHouseService.checkIfExistsTable(tableName);
        Assert.isTrue(existsTable, "数据表不存在");
        List<HashMap<String, String>> list = clickHouseService.desc(tableName);
        if(CollectionUtil.isEmpty(list)){
            return Collections.emptyList();
        }
        List<Column> columns = list.stream().map(item -> {
            ValueType valueType = ValueType.valueOf("STRING");
            String name = item.get("name");
            String type = item.get("type");
            String[] names = new String[]{tableName,name};
            List<String> asList = Arrays.asList(INT_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.NUMERIC;
            }
            asList = Arrays.asList(UINT_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.NUMERIC;
            }
            asList = Arrays.asList(FLOAT_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.NUMERIC;
            }
            asList = Arrays.asList(DEC_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.NUMERIC;
            }
            asList = Arrays.asList(STR_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.STRING;
            }
            asList = Arrays.asList(BOOLEAN_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.BOOLEAN;
            }
            asList = Arrays.asList(DATE_TYPE);
            if(asList.contains(type)){
                valueType = ValueType.DATE;
            }
            if(type.indexOf(DECIMAL_TYPE) !=-1){
                valueType = ValueType.NUMERIC;
            }
            return Column.builder().name(names).type(valueType).build();
        }).collect(Collectors.toList());
        return columns;
    }

    /**
     * 在本地数据库ClickHouse中执行
     * @param queryScript
     * @param queryParam
     * @return
     */
    public Dataframe executeOnLocal(QueryScript queryScript, ExecuteParam queryParam) throws Exception{
        Dataframe dataframe;
        DefaultDataProviderService dataProviderService = new DefaultDataProviderService();
        String queryKey = dataProviderService.getQueryKey(null, queryScript, queryParam);

        if (queryParam.isCacheEnable()) {
            dataframe = getFromCache(queryKey);
            if (dataframe != null) {
                return dataframe;
            }
        }
        dataframe = runOptimize(queryKey, null, queryScript, queryParam);
        if (queryParam.isCacheEnable()) {
            setCache(queryKey, dataframe, queryParam.getCacheExpires());
        }
        if (dataframe == null) {
            return Dataframe.empty();
        }
        return dataframe;
    }

    /**
     * 远程数据源执行方法
     * @param source
     * @param queryScript
     * @param param
     * @return
     * @throws Exception
     */
    public Dataframe executeOnSource(DataProviderSource source, QueryScript queryScript, ExecuteParam param) throws Exception {
        Dataframe dataframe;

        DataProviderService dataProviderService = getDataProviderService(source.getType());

        String queryKey = dataProviderService.getQueryKey(source, queryScript, param);

        if (param.isCacheEnable()) {
            dataframe = getFromCache(queryKey);
            if (dataframe != null) {
                return dataframe;
            }
        }
        if (param.isConcurrencyOptimize()) {
            dataframe = runOptimize(queryKey, source, queryScript, param);
        } else {
            dataframe = run(source, queryScript, param);
        }
        if (param.isCacheEnable()) {
            setCache(queryKey, dataframe, param.getCacheExpires());
        }

        return dataframe;

    }

    public Set<StdSqlOperator> supportedStdFunctions(DataProviderSource source) {
        return getDataProviderService(source.getType()).supportedStdFunctions(source);
    }

    public boolean validateFunction(DataProviderSource source, String snippet) {
        DataProviderService provider = getDataProviderService(source.getType());
        return provider.validateFunction(source, snippet);
    }

    public void updateSource(DataProviderSource source) {
        DataProviderService providerService = getDataProviderService(source.getType());
        providerService.resetSource(source);
    }

    private void excludeColumns(Dataframe data, Set<SelectColumn> include) {
        if (data == null
                || CollectionUtils.isEmpty(data.getColumns())
                || include == null
                || include.size() == 0
                || include.stream().anyMatch(selectColumn -> selectColumn.getColumnKey().contains("*"))) {
            return;
        }

        List<Integer> excludeIndex = new LinkedList<>();
        for (int i = 0; i < data.getColumns().size(); i++) {
            Column column = data.getColumns().get(i);
            if (include
                    .stream()
                    .noneMatch(selectColumn ->
                            column.columnKey().equals(selectColumn.getColumnKey())
                                    || column.columnKey().equals(selectColumn.getAlias())
                                    || column.columnKey().contains(selectColumn.getColumnKey()))) {
                excludeIndex.add(i);
            }
        }
        if (excludeIndex.size() > 0) {
            data.getRows().parallelStream().forEach(row -> {
                for (Integer index : excludeIndex) {
                    row.set(index, null);
                }
            });
        }
    }


    private DataProviderService getDataProviderService(String type) {
        Map<String, DataProviderService> map = getDataProviders();
        DataProviderService dataProviderService = map.get(type);
        if (dataProviderService == null) {
            Exceptions.msg("No data provider type " + type);
        }
        return dataProviderService;
    }

    @Override
    public Dataframe run(DataProviderSource source, QueryScript queryScript, ExecuteParam param) throws Exception {
        Dataframe dataframe;
        if(source != null){
            DataProviderService dataProviderService = getDataProviderService(source.getType());
            dataframe = dataProviderService.execute(source, queryScript, param);
            excludeColumns(dataframe, param.getIncludeColumns());
        } else {
            DefaultDataProviderService dataProviderService = new DefaultDataProviderService();
            dataframe = dataProviderService.execute(source,queryScript,param);
        }
        return dataframe;
    }

    @Override
    public Map<String, Column> parseSchema(String str) {
        DefaultDataProviderService dataProviderService = new DefaultDataProviderService();
        return dataProviderService.parseSchema(str);
    }


}
