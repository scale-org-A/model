
package com.ikas.ai.common.dataprovider.jdbc;

import com.ikas.ai.common.dataprovider.calcite.SqlParserUtils;
import com.ikas.ai.common.dataprovider.calcite.SqlVariableVisitor;
import com.ikas.ai.common.dataprovider.consts.Const;
import com.ikas.ai.common.dataprovider.jdbc.script.VariablePlaceholder;
import com.ikas.ai.common.dataprovider.model.ScriptVariable;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.parser.SqlParseException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
public class SqlParserVariableResolver {

    public static List<VariablePlaceholder> resolve(SqlDialect sqlDialect, String srcSql, Map<String, ScriptVariable> variableMap) throws SqlParseException {
        if (StringUtils.isBlank(srcSql) || CollectionUtils.isEmpty(variableMap)) {
            return Collections.emptyList();
        }
        SqlNode sqlNode = SqlParserUtils.createParser(srcSql, sqlDialect).parseQuery();
        SqlVariableVisitor visitor = new SqlVariableVisitor(sqlDialect, srcSql, Const.DEFAULT_VARIABLE_QUOTE, variableMap);
        sqlNode.accept(visitor);
        return visitor.getVariablePlaceholders();
    }

}
