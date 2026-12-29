package com.ikas.ai.server.module.dataprovider.service.impl;

import com.ikas.ai.common.dataprovider.calcite.SqlParserUtils;
import com.ikas.ai.common.dataprovider.calcite.dialect.ClickHouseSqlDialectSupport;
import com.ikas.ai.common.dataprovider.calcite.dialect.SqlStdOperatorSupport;
import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.jdbc.SqlScriptRender;
import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.dataprovider.exception.Exceptions;
import com.ikas.ai.server.module.dataprovider.service.DataProviderService;
import com.ikas.ai.server.module.dataprovider.util.DateUtils;
import com.ikas.ai.server.module.flow.utils.Application;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateParser;
import org.apache.commons.lang3.time.FastDateFormat;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
public class DefaultDataProviderService extends DataProviderService {

    public static final String TEST_DATA_SIZE = "size";

    public static final String SCHEMAS = "schemas";

    public static final String DEFAULT_DB = "default";

    protected static final String COLUMN_TYPE = "type";

    protected static final String COLUMN_NAME = "name";

    protected static final String TABLE = "tableName";

    protected static final String COLUMNS = "columns";


    @Override
    public Object test(DataProviderSource source) throws Exception {
        PageInfo pageInfo = PageInfo.builder()
                .pageNum(1)
                .pageSize(Integer.parseInt(source.getProperties().getOrDefault(TEST_DATA_SIZE, "100").toString()))
                .countTotal(false)
                .build();
        ExecuteParam executeParam = ExecuteParam.empty();
        executeParam.setPageInfo(pageInfo);
        return execute(source, null, executeParam);
    }

    @Override
    public Set<String> readAllDatabases(DataProviderSource source) {
        return Collections.singleton(DEFAULT_DB);
    }

    @Override
    public Set<String> readTables(DataProviderSource source, String database) {

        List<Map<String, Object>> schemas = (List<Map<String, Object>>) source.getProperties().get(SCHEMAS);

        if (CollectionUtils.isEmpty(schemas)) {
            return Collections.emptySet();
        }
        return schemas.stream()
                .map(s -> s.get(TABLE).toString())
                .collect(Collectors.toSet());
    }

    @Override
    public Set<Column> readTableColumns(DataProviderSource source, String schema, String table) {

        List<Map<String, Object>> schemas = (List<Map<String, Object>>) source.getProperties().get(SCHEMAS);

        List<Map<String, String>> columns = null;
        for (Map<String, Object> o : schemas) {
            if (table.equals(o.get(TABLE))) {
                columns = (List<Map<String, String>>) o.get(COLUMNS);
            }
        }
        if (columns == null) {
            return Collections.emptySet();
        }
        return columns.stream().map(col -> {
            Column column = new Column();
            column.setName(col.get(COLUMN_NAME));
            column.setType(ValueType.valueOf(col.get(COLUMN_TYPE).toUpperCase()));
            return column;
        }).collect(Collectors.toSet());

    }

    @Override
    public String getConfigDisplayName(String name) {
        return null;
    }

    @Override
    public String getConfigDescription(String name) {
        return null;
    }

    @Override
    public void close() throws IOException {

    }

    public String getQueryKey(QueryScript script, ExecuteParam executeParam) throws SqlParseException {
        ClickHouseSqlDialectSupport clickHouseSqlDialectSupport = new ClickHouseSqlDialectSupport();
        SqlScriptRender render = new SqlScriptRender(script, executeParam, clickHouseSqlDialectSupport, false, true);
        String md5Hex = DigestUtils.md5Hex(render.render(true, true));
        return "Q" + md5Hex;
    }

    @Override
    public String getQueryKey(DataProviderSource config, QueryScript script, ExecuteParam executeParam) throws Exception {
        return getQueryKey(script, executeParam);
    }

    public Dataframe execute(QueryScript script, ExecuteParam executeParam) throws Exception {
        Dataframe dataframe;
        ClickHouseSqlDialectSupport clickHouseSqlDialectSupport = new ClickHouseSqlDialectSupport();
        SqlScriptRender render = new SqlScriptRender(script
                , executeParam
                , clickHouseSqlDialectSupport
                , false
                , true);

        String sql = render.render(true, true);
        log.info(sql);
        ClickHouseService clickHouseService = Application.getBean(ClickHouseService.class);
        dataframe = clickHouseService.executeSQL(sql);
        // fix page info
        if (executeParam.getPageInfo().isCountTotal()) {
            int total = clickHouseService.executeCountSql(render.render(true, false));
            executeParam.getPageInfo().setTotal(total);
            dataframe.setPageInfo(executeParam.getPageInfo());
        }
        dataframe.setScript(sql);
        return dataframe;
    }

    @Override
    public Dataframe execute(DataProviderSource config, QueryScript queryScript, ExecuteParam executeParam) throws Exception {
        Dataframe dataframe = execute(queryScript,executeParam);
        return dataframe;
    }

    @Override
    public Set<StdSqlOperator> supportedStdFunctions(DataProviderSource source) {
        SqlDialect sqlDialect = new ClickHouseSqlDialectSupport();

        if (!(sqlDialect instanceof SqlStdOperatorSupport)) {
            return super.supportedStdFunctions(source);
        }

        return ((SqlStdOperatorSupport) sqlDialect).supportedOperators();
    }


    protected List<Column> parseColumns(Map<String, Object> schema) {
        List<Column> columns = null;
        try {
            List<Map<String, String>> columnConfig = (List<Map<String, String>>) schema.get(COLUMNS);
            if (!CollectionUtils.isEmpty(columnConfig)) {
                columns = columnConfig
                        .stream()
                        .map(c -> Column.of(ValueType.valueOf(c.get(COLUMN_TYPE)), c.get(COLUMN_NAME)))
                        .collect(Collectors.toList());
            }
        } catch (ClassCastException ignored) {
        }
        return columns;
    }


    @Override
    public boolean validateFunction(DataProviderSource source, String snippet) {
        try {
            SqlParserUtils.parseSnippet(snippet);
        } catch (Exception e) {
            Exceptions.e(e);
        }

        return true;
    }

    @Override
    public void resetSource(DataProviderSource source) {

    }

    @Override
    public Map<String, Column> parseSchema(String str) {
        return null;
    }

    protected List<List<Object>> parseValues(List<List<Object>> values, List<Column> columns) {
        if (CollectionUtils.isEmpty(values)) {
            return values;
        }
        if (values.get(0).size() != columns.size()) {
            Exceptions.msg("message.provider.default.schema", values.get(0).size() + ":" + columns.size());
        }
        values.stream().forEach(vals -> {
            for (int i = 0; i < vals.size(); i++) {
                Object val = vals.get(i);
                if (val == null) {
                    vals.set(i, null);
                    continue;
                }
                switch (columns.get(i).getType()) {
                    case STRING:
                        val = val.toString();
                        break;
                    case NUMERIC:
                        if (val instanceof Number) {
                            break;
                        }
                        if (StringUtils.isBlank(val.toString())) {
                            val = null;
                        } else if (NumberUtils.isDigits(val.toString())) {
                            val = Long.parseLong(val.toString());
                        } else if (NumberUtils.isNumber(val.toString())) {
                            val = Double.parseDouble(val.toString());
                        } else {
                            val = null;
                        }
                        break;
                    case DATE:
                        if (val instanceof Date) {
                            break;
                        }
                        String fmt = columns.get(i).getFmt();
                        if (StringUtils.isBlank(fmt)) {
                            fmt = DateUtils.inferDateFormat(val.toString());
                            columns.get(i).setFmt(fmt);
                        }
                        if (StringUtils.isNotBlank(fmt)) {
                            DateParser parser = FastDateFormat.getInstance(fmt);
                            try {
                                val = parser.parse(val.toString());
                            } catch (ParseException e) {
                                val = null;
                            }
                        } else {
                            val = null;
                        }
                    default:
                }
                vals.set(i, val);
            }
        });
        return values;
    }

    protected void removeHeader(List<List<Object>> values) {
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        boolean isHeader = values.get(0).stream()
                .allMatch(typedValue -> typedValue instanceof String);
        if (isHeader) {
            values.remove(0);
        }
    }

    protected boolean isCacheEnabled(DataProviderSource config) {
        try {
            return (boolean) config.getProperties().getOrDefault("cacheEnable", false);
        } catch (Exception e) {
            return false;
        }
    }

    protected Date getExpireTime(DataProviderSource config) {
        Object cacheTimeout = config.getProperties().get("cacheTimeout");
        if (cacheTimeout == null) {
            Exceptions.msg("cache timeout can not be empty");
        }
        Calendar instance = Calendar.getInstance();
        instance.add(Calendar.MINUTE, Integer.parseInt(cacheTimeout.toString()));
        return instance.getTime();
    }

}
