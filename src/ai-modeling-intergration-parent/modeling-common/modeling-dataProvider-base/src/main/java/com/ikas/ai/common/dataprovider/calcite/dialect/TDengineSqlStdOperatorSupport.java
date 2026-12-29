
package com.ikas.ai.common.dataprovider.calcite.dialect;

import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import org.apache.calcite.sql.SqlCall;
import org.apache.calcite.sql.SqlWriter;
import org.apache.calcite.sql.dialect.MysqlSqlDialect;

import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

import static com.ikas.ai.common.dataprovider.enums.StdSqlOperator.*;


/**
 * TDengine数据库函数支持
 * @author dbh
 */
public class TDengineSqlStdOperatorSupport extends MysqlSqlDialect implements SqlStdOperatorSupport, FetchAndOffsetSupport {

    static ConcurrentSkipListSet<StdSqlOperator> OWN_SUPPORTED = new ConcurrentSkipListSet<>(
            EnumSet.of(ABS, ACOS,COS, ASIN, ATAN, CEIL, FLOOR, LOG, POW, ROUND, SIN, SQRT,TAN,
                    CHAR_LENGTH, CONCAT, CONCAT_WS, LENGTH, LOWER, UPPER, LTRIM, RTRIM, SUBSTR,
                    CAST, TO_ISO8601, TO_JSON,  TO_UNIXTIMESTAMP,
                    NOW, TIMEDIFF, TIMETRUNCATE, TIMEZONE, TODAY,
                    APERCENTILE, AVG, COUNT, ELAPSED, LEASTSQUARES, SPREAD, STDDEV, SUM, HYPERLOGLOG, HISTOGRAM, PERCENTILE,
                    BOTTOM, FIRST ,INTERP, LAST, LAST_ROW, MAX, MIN, MODE, SAMPLE, TAIL, TOP, UNIQUE,
                    CSUM, DERIVATIVE, DIFF, IRATE, MAVG, STATECOUNT, STATEDURATION, TWA,
                    DATABASE, CLIENT_VERSION, SERVER_VERSION, SERVER_STATUS
            ));



    public TDengineSqlStdOperatorSupport() {
        this(DEFAULT_CONTEXT);
    }

    private TDengineSqlStdOperatorSupport(Context context) {
        super(context);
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
            case TRUNC:
                renameCallOperator("TRUNCATE", call);
                break;
            case DAY_OF_MONTH:
                renameCallOperator("DAYOFMONTH", call);
                break;
            case AGG_DATE_YEAR:
                writer.print("YEAR(" + call.getOperandList().get(0).toString() + ")");
                return true;
            case AGG_DATE_QUARTER: {
                String columnName = call.getOperandList().get(0).toString();
                writer.print("CONCAT(DATE_FORMAT("+columnName+",'%Y-'),QUARTER("+columnName+"))");
                return true;
            }
            case AGG_DATE_MONTH:
                writer.print("DATE_FORMAT(" + call.getOperandList().get(0).toString() + ",'%Y-%m')");
                return true;
            case AGG_DATE_WEEK:
                writer.print("DATE_FORMAT(" + call.getOperandList().get(0).toString() + ",'%x-%v')");
                return true;
            case AGG_DATE_DAY:
                writer.print("DATE_FORMAT(" + call.getOperandList().get(0).toString() + ",'%Y-%m-%d')");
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
