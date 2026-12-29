package com.ikas.ai.common.dataprovider.calcite;

import com.ikas.ai.common.dataprovider.freemarker.FreemarkerContext;
import com.ikas.ai.common.dataprovider.jdbc.SqlSplitter;
import com.ikas.ai.common.dataprovider.jdbc.script.SqlStringUtils;
import com.ikas.ai.common.dataprovider.model.QueryScript;
import com.ikas.ai.common.dataprovider.model.ScriptVariable;
import org.apache.calcite.sql.SqlBasicCall;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlIdentifier;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SqlQueryScriptProcessor implements QueryScriptProcessor {

    private static final String T = "DATART_VTABLE";

    private final boolean enableSpecialSQL;

    private final SqlDialect sqlDialect;

    public SqlQueryScriptProcessor(boolean enableSpecialSQL, SqlDialect sqlDialect) {
        this.enableSpecialSQL = enableSpecialSQL;
        this.sqlDialect = sqlDialect;
    }

    @Override
    public QueryScriptProcessResult process(QueryScript queryScript) {

        String script;

        //用freemarker处理脚本中的条件表达式
        Map<String, ?> dataMap = queryScript.getVariables()
                .stream()
                .collect(Collectors.toMap(ScriptVariable::getName,
                        variable -> {
                            if (CollectionUtils.isEmpty(variable.getValues())) {
                                return "";
                            } else if (variable.getValues().size() == 1) {
                                return variable.getValues().iterator().next();
                            } else return variable.getValues();
                        }));
        String queryScriptSQL = queryScript.getScript();
        //去除别名中的表名，防止出错
        queryScriptSQL = SqlStringUtils.cleanupTableCloumnAlias(queryScriptSQL);

        script = FreemarkerContext.process(queryScriptSQL, dataMap);

        script = SqlStringUtils.cleanupSqlComments(script, sqlDialect);

        script = SqlStringUtils.replaceFragmentVariables(script, queryScript.getVariables());

        script = StringUtils.appendIfMissing(script, " ", " ");
        script = StringUtils.prependIfMissing(script, " ", " ");


        final String selectSql0 = parseSelectSql(script);

        if (StringUtils.isEmpty(selectSql0)) {
            throw new RuntimeException("数据为空");
        }

        String selectSql = SqlStringUtils.cleanupSql(selectSql0);


        if (StringUtils.isNotBlank(selectSql)) {
            selectSql = SqlStringUtils.removeEndDelimiter(selectSql);
        }
        selectSql = StringUtils.appendIfMissing(selectSql, " ", " ");
        selectSql = StringUtils.prependIfMissing(selectSql, " ", " ");

        SqlBasicCall sqlBasicCall = new SqlBasicCall(SqlStdOperatorTable.AS
                , new SqlNode[]{new SqlFragment("(" + selectSql + ")"), new SqlIdentifier(T, SqlParserPos.ZERO)}
                , SqlParserPos.ZERO);
        QueryScriptProcessResult result = new QueryScriptProcessResult();
        result.setFrom(sqlBasicCall);
        result.setTablePrefix(T);
        result.setWithDefaultPrefix(true);
        return result;
    }

    private String parseSelectSql(String script) {
        String selectSql = null;
        List<String> sqls = SqlSplitter.splitEscaped(script, SqlSplitter.DEFAULT_DELIMITER);
        for (String sql : sqls) {
            SqlNode sqlNode;
            try {
                sqlNode = SqlParserUtils.createParser(sql, sqlDialect).parseQuery();
            } catch (Exception e) {
                if (SqlValidateUtils.validateQuery(sql, enableSpecialSQL)) {
                    if (selectSql != null) {
                        throw new RuntimeException("selectSql不为空");
                    }
                    selectSql = sql;
                }
                continue;
            }
            if (SqlValidateUtils.validateQuery(sqlNode, enableSpecialSQL)) {
                if (selectSql != null) {
                    throw new RuntimeException("selectSql不为空");
                }
                selectSql = sql;
            }
        }

        if (selectSql == null) {
            selectSql = sqls.get(sqls.size() - 1);
        }

        return selectSql;
    }


}
