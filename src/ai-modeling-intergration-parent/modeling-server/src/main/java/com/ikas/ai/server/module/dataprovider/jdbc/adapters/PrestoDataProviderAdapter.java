package com.ikas.ai.server.module.dataprovider.jdbc.adapters;

import com.ikas.ai.common.dataprovider.calcite.dialect.FetchAndOffsetSupport;
import com.ikas.ai.common.dataprovider.model.ForeignKey;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrestoDataProviderAdapter extends JdbcDataProviderAdapter implements FetchAndOffsetSupport {

    @Override
    protected Map<String, List<ForeignKey>> getImportedKeys(DatabaseMetaData metadata, String database, String table) throws SQLException {
        return new HashMap<>();
    }
}
