package com.ikas.ai.common.dataprovider.calcite.dialect;

import org.apache.calcite.sql.dialect.ClickHouseSqlDialect;

public class ClickHouseSqlDialectSupport extends ClickHouseSqlDialect {

    private ClickHouseSqlDialectSupport(Context context) {
        super(context);
    }

    public ClickHouseSqlDialectSupport() {
        this(DEFAULT_CONTEXT);
    }

}
