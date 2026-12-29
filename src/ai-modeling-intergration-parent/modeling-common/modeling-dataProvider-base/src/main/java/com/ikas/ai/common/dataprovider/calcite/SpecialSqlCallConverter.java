
package com.ikas.ai.common.dataprovider.calcite;

import com.ikas.ai.common.dataprovider.calcite.custom.CustomSqlBetweenOperator;
import com.ikas.ai.common.dataprovider.utils.ReflectUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.fun.SqlBetweenOperator;


@Slf4j
public class SpecialSqlCallConverter {

    /**
     * convert some special sql call to custom sql call
     */
    public static SqlCall convert(SqlCall sqlCall) {
        if (sqlCall == null) {
            return null;
        }
        switch (sqlCall.getOperator().getKind()) {
            case BETWEEN:
                return convertBetween(sqlCall);
            default:
                return sqlCall;
        }
    }

    public static SqlCall convertBetween(SqlCall sqlCall) {
        try {
            SqlBetweenOperator operator = (SqlBetweenOperator) sqlCall.getOperator();
            CustomSqlBetweenOperator customSqlBetweenOperator = new CustomSqlBetweenOperator(operator.flag, operator.isNegated());
            ReflectUtils.setFiledValue(sqlCall, "operator", customSqlBetweenOperator);
        } catch (Exception e) {
            log.error("spacial call convert error", e);
        }
        return sqlCall;
    }

}
