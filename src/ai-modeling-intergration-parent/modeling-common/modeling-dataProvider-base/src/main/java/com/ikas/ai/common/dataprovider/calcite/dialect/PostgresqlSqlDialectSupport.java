package com.ikas.ai.common.dataprovider.calcite.dialect;

import org.apache.calcite.sql.dialect.PostgresqlSqlDialect;

public class PostgresqlSqlDialectSupport extends PostgresqlSqlDialect {

    public PostgresqlSqlDialectSupport() {
        this(DEFAULT_CONTEXT);
    }
    private PostgresqlSqlDialectSupport(Context context) { super(context); }

}
