
package com.ikas.ai.common.dataprovider.jdbc;

import lombok.Data;

import java.util.Properties;

@Data
public class JdbcProperties {

    private String dbType;

    private String url;

    private String user;

    private String password;

    private String driverClass;

    private Properties properties;

    private boolean enableSpecialSql;

    @Override
    public String toString() {
        return "JdbcConnectionProperties{" +
                "dbType='" + dbType + '\'' +
                ", url='" + url + '\'' +
                ", user='" + user + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
