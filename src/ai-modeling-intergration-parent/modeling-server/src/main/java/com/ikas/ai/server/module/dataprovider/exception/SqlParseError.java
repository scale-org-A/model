
package com.ikas.ai.server.module.dataprovider.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SqlParseError extends RuntimeException {

    public SqlParseError(Throwable e) {
        super(e);
    }

    private String sql;

    private String dbType;

    public String toString() {
        return "SQL:" + sql + " \r\n" +
                "DB: " + dbType + " \r\n" +
                "EXCEPTION:" + getMessage();
    }

}
