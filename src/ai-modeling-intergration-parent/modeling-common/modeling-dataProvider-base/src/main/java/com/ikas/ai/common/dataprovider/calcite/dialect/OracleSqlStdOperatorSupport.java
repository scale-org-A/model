package com.ikas.ai.common.dataprovider.calcite.dialect;

import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlWriter;
import org.apache.calcite.sql.dialect.OracleSqlDialect;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

import static com.ikas.ai.common.dataprovider.enums.StdSqlOperator.*;


public class OracleSqlStdOperatorSupport extends OracleSqlDialect implements SqlStdOperatorSupport {

    static ConcurrentSkipListSet<StdSqlOperator> OWN_SUPPORTED = new ConcurrentSkipListSet<>(
            EnumSet.of(STDDEV, ABS, CEILING, FLOOR, POWER, ROUND, SQRT, EXP, LOG10, RAND, DEGREES, RADIANS,
            SIGN, ACOS, ASIN, ATAN, ATAN2, SIN, COS, TAN, COT, LENGTH, CONCAT, REPLACE, SUBSTRING, LOWER, UPPER, LTRIM, RTRIM, TRIM,
            NOW, AGG_DATE_YEAR, AGG_DATE_QUARTER, AGG_DATE_MONTH, AGG_DATE_WEEK, AGG_DATE_DAY));

    static {
        OWN_SUPPORTED.addAll(SUPPORTED);
    }

    public OracleSqlStdOperatorSupport() {
        this(DEFAULT_CONTEXT);
    }

    private OracleSqlStdOperatorSupport(Context context) {
        super(context);
    }

    @Override
    public String quoteIdentifier(String val) {
        return val;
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
            case NOW:
                writer.print("SYSDATE");
                return true;
            case AGG_DATE_YEAR:
                writer.print("TO_CHAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ",'YYYY')");
                return true;
            case AGG_DATE_QUARTER:
                writer.print("TO_CHAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ",'YYYY-Q')");
                return true;
            case AGG_DATE_MONTH:
                writer.print("TO_CHAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ",'YYYY-MM')");
                return true;
            case AGG_DATE_WEEK:
                writer.print("TO_CHAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ",'IYYY-IW')");
                return true;
            case AGG_DATE_DAY:
                writer.print("TO_CHAR(" + call.getOperandList().get(0).toSqlString(this).getSql() + ",'YYYY-MM-DD')");
                return true;
            default:
                break;
        }
        return false;
    }

    @Override
    public void quoteStringLiteral(StringBuilder buf, String charsetName, String val) {
        buf.append(literalQuoteString);
        buf.append(val.replace(literalEndQuoteString, literalEscapedQuote));
        buf.append(literalEndQuoteString);
    }

    @Override
    public Set<StdSqlOperator> supportedOperators() {
        return OWN_SUPPORTED;
    }

}