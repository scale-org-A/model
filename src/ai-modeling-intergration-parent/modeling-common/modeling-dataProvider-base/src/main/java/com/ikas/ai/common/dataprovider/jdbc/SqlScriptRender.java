
package com.ikas.ai.common.dataprovider.jdbc;

import com.ikas.ai.common.dataprovider.calcite.*;
import com.ikas.ai.common.dataprovider.jdbc.script.ReplacementPair;
import com.ikas.ai.common.dataprovider.jdbc.script.ScriptRender;
import com.ikas.ai.common.dataprovider.jdbc.script.SqlStringUtils;
import com.ikas.ai.common.dataprovider.jdbc.script.VariablePlaceholder;
import com.ikas.ai.common.dataprovider.model.ExecuteParam;
import com.ikas.ai.common.dataprovider.model.QueryScript;
import com.ikas.ai.common.dataprovider.model.ScriptVariable;
import com.ikas.ai.common.dataprovider.model.SqlParseError;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.map.CaseInsensitiveMap;
import org.apache.commons.lang3.StringUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.ikas.ai.common.dataprovider.consts.Const.VARIABLE_PATTERN;


@EqualsAndHashCode(callSuper = true)
@Slf4j
public class SqlScriptRender extends ScriptRender {

    public static final String TRUE_CONDITION = "1=1";

    public static final String FALSE_CONDITION = "1=0";

    private final SqlDialect sqlDialect;

    // special sql execute permission config from datasource
    private final boolean enableSpecialSQL;

    // default all identifiers
    private final boolean quoteIdentifiers;

    public SqlScriptRender(QueryScript queryScript, ExecuteParam executeParam, SqlDialect sqlDialect) {
        this(queryScript, executeParam, sqlDialect, false);
    }

    public SqlScriptRender(QueryScript queryScript, ExecuteParam executeParam, SqlDialect sqlDialect, boolean enableSpecialSQL) {
        this(queryScript, executeParam, sqlDialect, enableSpecialSQL, true);
    }

    public SqlScriptRender(QueryScript queryScript, ExecuteParam executeParam, SqlDialect sqlDialect, boolean enableSpecialSQL, boolean quoteIdentifiers) {
        super(queryScript, executeParam);
        this.sqlDialect = sqlDialect;
        this.enableSpecialSQL = enableSpecialSQL;
        this.quoteIdentifiers = quoteIdentifiers;
    }

    public String render(boolean withExecuteParam, boolean withPage) throws SqlParseException {
        //get the original value before processing the script
        QueryScriptProcessResult result = getScriptProcessor().process(queryScript);
        String selectSql;
        // build with execute params
        if (withExecuteParam) {
            selectSql = SqlBuilder.builder()
                    .withExecuteParam(executeParam)
                    .withDialect(sqlDialect)
                    .withQueryScriptProcessResult(result)
                    .withAddDefaultNamePrefix(result.isWithDefaultPrefix())
                    .withDefaultNamePrefix(result.getTablePrefix())
                    .withPage(withPage)
                    .withQuoteIdentifiers(quoteIdentifiers)
                    .build();
        } else {
            selectSql = SqlBuilder.builder()
                    .withDialect(sqlDialect)
                    .withQueryScriptProcessResult(result)
                    .withAddDefaultNamePrefix(result.isWithDefaultPrefix())
                    .withDefaultNamePrefix(result.getTablePrefix())
                    .withQuoteIdentifiers(quoteIdentifiers)
                    .build();
        }
        selectSql = SqlStringUtils.replaceFragmentVariables(selectSql, queryScript.getVariables());

        selectSql = SqlStringUtils.cleanupSql(selectSql);

        selectSql = replaceVariables(selectSql);

        return selectSql;
    }

    public QueryScriptProcessor getScriptProcessor() {
        switch (queryScript.getScriptType()) {
            case SQL:
                return new SqlQueryScriptProcessor(enableSpecialSQL, sqlDialect);
            case STRUCT:
                return new StructScriptProcessor();
            default:
                return null;
        }
    }


    public String replaceVariables(String selectSql) throws SqlParseException {

        if (StringUtils.isBlank(selectSql)
                || CollectionUtils.isEmpty(queryScript.getVariables())
                || !containsVariable(selectSql)) {
            return selectSql;
        }

        Map<String, ScriptVariable> variableMap = new CaseInsensitiveMap<>();

        if (CollectionUtils.isNotEmpty(queryScript.getVariables())) {
            for (ScriptVariable variable : queryScript.getVariables()) {
                variableMap.put(variable.getNameWithQuote(), variable);
            }
        }

        List<VariablePlaceholder> placeholders = null;
        try {
            placeholders = SqlParserVariableResolver.resolve(sqlDialect, selectSql, variableMap);
        } catch (Exception e) {
            SqlParseError sqlParseError = new SqlParseError(e);
            sqlParseError.setSql(selectSql);
            sqlParseError.setDbType(sqlDialect.getDatabaseProduct().name());
            placeholders = RegexVariableResolver.resolve(sqlDialect, selectSql, variableMap);
        }

        placeholders = placeholders.stream()
                .sorted(Comparator.comparingDouble(holder -> (holder instanceof SimpleVariablePlaceholder) ? 1000 + holder.getOriginalSqlFragment().length() : -holder.getOriginalSqlFragment().length()))
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(placeholders)) {
            for (VariablePlaceholder placeholder : placeholders) {
                ReplacementPair replacementPair = placeholder.replacementPair();
                selectSql = StringUtils.replaceIgnoreCase(selectSql, replacementPair.getPattern(), replacementPair.getReplacement());
            }
        }

        return selectSql;
    }

    private boolean containsVariable(String sql) {
        if (StringUtils.isBlank(sql)) {
            return false;
        }
        return VARIABLE_PATTERN.matcher(sql).find();
    }

}
