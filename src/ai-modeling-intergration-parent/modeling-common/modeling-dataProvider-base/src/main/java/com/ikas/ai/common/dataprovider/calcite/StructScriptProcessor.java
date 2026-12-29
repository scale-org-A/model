
package com.ikas.ai.common.dataprovider.calcite;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.common.dataprovider.jdbc.script.JoinCondition;
import com.ikas.ai.common.dataprovider.jdbc.script.StructScript;
import com.ikas.ai.common.dataprovider.jdbc.script.TableJoin;
import com.ikas.ai.common.dataprovider.model.QueryScript;
import org.apache.calcite.sql.*;
import org.apache.calcite.sql.fun.SqlStdOperatorTable;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;

public class StructScriptProcessor implements QueryScriptProcessor {
    @Override
    public QueryScriptProcessResult process(QueryScript queryScript) {
        StructScript structScript = JSON.parseObject(queryScript.getScript(), StructScript.class);

        if (structScript.getTable() == null || structScript.getTable().length == 0) {
            throw new RuntimeException("Join table can not be empty!");
        }

        SqlNode sqlJoin = SqlNodeUtils.createSqlIdentifier(structScript.getTable());

        QueryScriptProcessResult result = new QueryScriptProcessResult();
        result.setWithDefaultPrefix(false);
        if (CollectionUtils.isEmpty(structScript.getJoins())) {
            result.setFrom(sqlJoin);
            return result;
        }
        for (TableJoin tableJoin : structScript.getJoins()) {
            SqlNode conditionNode = null;
            if (!CollectionUtils.isEmpty(tableJoin.getConditions())) {
                for (JoinCondition joinCondition : tableJoin.getConditions()) {
                    if (!joinCondition.isValid()) {
                        continue;
                    }
                    SqlBasicCall condition = new SqlBasicCall(SqlStdOperatorTable.EQUALS
                            , new SqlNode[]{SqlNodeUtils.createSqlIdentifier(joinCondition.getLeft())
                            , SqlNodeUtils.createSqlIdentifier(joinCondition.getRight())}
                            , SqlParserPos.ZERO);
                    if (conditionNode == null) {
                        conditionNode = condition;
                    } else {
                        conditionNode = SqlNodeUtils.createSqlBasicCall(SqlStdOperatorTable.AND, Arrays.asList(conditionNode, condition));
                    }
                }
            }
            sqlJoin = new SqlJoin(SqlParserPos.ZERO
                    , sqlJoin
                    , SqlLiteral.createBoolean(false, SqlParserPos.ZERO)
                    , tableJoin.getJoinType().symbol(SqlParserPos.ZERO)
                    , SqlNodeUtils.createSqlIdentifier(tableJoin.getTable())
                    , SqlLiteral.createSymbol(JoinConditionType.ON, SqlParserPos.ZERO)
                    , conditionNode
            );
        }
        result.setFrom(sqlJoin);
        return result;
    }

}
