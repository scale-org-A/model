
package com.ikas.ai.common.dataprovider.calcite.dialect;

import com.ikas.ai.common.dataprovider.jdbc.JdbcDriverInfo;
import com.ikas.ai.common.dataprovider.utils.BeanUtils;
import org.apache.calcite.avatica.util.Casing;
import org.apache.calcite.config.NullCollation;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlWriter;
import org.apache.calcite.sql.validate.SqlConformanceEnum;

public class CustomSqlDialect extends SqlDialect {

    private JdbcDriverInfo driverInfo;

    private CustomSqlDialect(Context context) {
        super(context);
    }

    public CustomSqlDialect(JdbcDriverInfo driverInfo) {
        this(createContext(driverInfo));
        this.driverInfo = driverInfo;
    }

    private static Context createContext(JdbcDriverInfo driverInfo) {
        BeanUtils.validate(driverInfo);
        return SqlDialect.EMPTY_CONTEXT
                .withDatabaseProductName(driverInfo.getName())
                .withDatabaseVersion(driverInfo.getVersion())
                .withConformance(SqlConformanceEnum.LENIENT)
                .withIdentifierQuoteString(driverInfo.getIdentifierQuote())
                .withLiteralQuoteString(driverInfo.getLiteralQuote())
                .withUnquotedCasing(Casing.UNCHANGED)
                .withNullCollation(NullCollation.LOW);
    }

    @Override
    public void unparseOffsetFetch(SqlWriter writer, SqlNode offset, SqlNode fetch) {
        if (driverInfo.getSupportSqlLimit() != null && driverInfo.getSupportSqlLimit()) {
            unparseFetchUsingLimit(writer, offset, fetch);
        } else {
            super.unparseOffsetFetch(writer, offset, fetch);
        }
    }
}
