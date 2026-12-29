
package com.ikas.ai.common.dataprovider.calcite.dialect;

import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import com.ikas.ai.common.dataprovider.jdbc.JdbcDriverInfo;
import org.apache.calcite.sql.SqlAbstractDateTimeLiteral;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlWriter;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

import static com.ikas.ai.common.dataprovider.enums.StdSqlOperator.*;


public class ImpalaSqlDialectSupport extends CustomSqlDialect implements SqlStdOperatorSupport {

    static ConcurrentSkipListSet<StdSqlOperator> OWN_SUPPORTED = new ConcurrentSkipListSet<>(
            EnumSet.of(AGG_DATE_YEAR, AGG_DATE_QUARTER, AGG_DATE_MONTH, AGG_DATE_WEEK, AGG_DATE_DAY));

    static {
        OWN_SUPPORTED.addAll(SUPPORTED);
    }

    public ImpalaSqlDialectSupport(JdbcDriverInfo driverInfo) {
        super(driverInfo);
    }

    @Override
    public void unparseOffsetFetch(SqlWriter writer, SqlNode offset, SqlNode fetch) {
        super.unparseFetchUsingLimit(writer, offset, fetch);
    }

    @Override
    public void unparseDateTimeLiteral(SqlWriter writer, SqlAbstractDateTimeLiteral literal, int leftPrec, int rightPrec) {
        writer.literal("'" + literal.toFormattedString() + "'");
    }

    @Override
    public void unparseCall(SqlWriter writer, SqlCall call, int leftPrec, int rightPrec) {
        if (isStdSqlOperator(call) && unparseStdSqlOperator(writer, call, leftPrec, rightPrec)) {
            return;
        }
        super.unparseCall(writer, call, leftPrec, rightPrec);
    }

    @Override
    public boolean unparseStdSqlOperator(SqlWriter writer, SqlCall call, int leftPrec, int rightPrec) {
        StdSqlOperator operator = symbolOf(call.getOperator().getName());
        switch (operator) {
            case AGG_DATE_YEAR:
                writer.print("YEAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ")");
                return true;
            case AGG_DATE_QUARTER: {
                String columnName = call.getOperandList().get(0).toSqlString(this).getSql();
                writer.print("CONCAT(CAST(YEAR("+columnName+") AS STRING), '-', CAST(QUARTER("+columnName+") AS STRING))");
                return true;
            }
            case AGG_DATE_MONTH: {
                String columnName = call.getOperandList().get(0).toSqlString(this).getSql();
                writer.print("FROM_UNIXTIME(UNIX_TIMESTAMP("+columnName+"), 'yyyy-MM')");
                return true;
            }
            case AGG_DATE_WEEK: {
                String columnName = call.getOperandList().get(0).toSqlString(this).getSql();
                writer.print("CONCAT(CAST(YEAR("+columnName+") AS STRING), '-', CAST(WEEK("+columnName+") AS STRING))");
                return true;
            }
            case AGG_DATE_DAY: {
                String columnName = call.getOperandList().get(0).toSqlString(this).getSql();
                writer.print("FROM_UNIXTIME(UNIX_TIMESTAMP("+columnName+"), 'yyyy-MM-dd')");
                return true;
            }
            default:
                break;
        }
        return false;
    }

    @Override
    public Set<StdSqlOperator> supportedOperators() {
        return OWN_SUPPORTED;
    }

}
