package com.ikas.ai.server.module.dataprovider.jdbc.adapters;

import com.ikas.ai.common.dataprovider.calcite.dialect.FetchAndOffsetSupport;
import org.apache.commons.lang3.StringUtils;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;

public class ClickHouseDataProviderAdapter extends JdbcDataProviderAdapter implements FetchAndOffsetSupport {

    @Override
    protected String readCurrDatabase(Connection conn, boolean isCatalog) throws SQLException {
        String url = jdbcProperties.getUrl().replaceFirst(".*://", "jdbc://");
        url = StringUtils.split(url, ";")[0];
        URI uri = URI.create(url);
        String database = uri.getPath().replace("/", "");
        if (StringUtils.isBlank(database)) {
            return null;
        }
        return super.readCurrDatabase(conn, isCatalog);
    }
}
