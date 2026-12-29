
package com.ikas.ai.common.dataprovider.jdbc;

import lombok.Data;


@Data
public class JdbcDriverInfo {

    private String dbType;

    private String version;

    private String name;

    private String driverClass;

    private String literalQuote;

    private String identifierQuote;

    private String sqlDialect;

    private String identifierEndQuote;

    private String identifierEscapedQuote;

    private String literalEndQuote;

    private String adapterClass;

    private String urlPrefix;

    private Boolean quoteIdentifiers;

    private Boolean supportSqlLimit;

    public boolean supportSqlLimit() {
        return supportSqlLimit != null && supportSqlLimit;
    }

}
