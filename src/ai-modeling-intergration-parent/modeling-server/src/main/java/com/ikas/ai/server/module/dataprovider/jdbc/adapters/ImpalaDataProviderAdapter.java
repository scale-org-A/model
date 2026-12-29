package com.ikas.ai.server.module.dataprovider.jdbc.adapters;

import com.ikas.ai.common.dataprovider.calcite.dialect.FetchAndOffsetSupport;
import com.ikas.ai.common.dataprovider.model.Dataframe;
import com.ikas.ai.common.dataprovider.model.ExecuteParam;
import com.ikas.ai.common.dataprovider.model.QueryScript;
import com.ikas.ai.common.dataprovider.model.sql.OrderOperator;
import org.apache.commons.collections4.CollectionUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;

public class ImpalaDataProviderAdapter extends JdbcDataProviderAdapter implements FetchAndOffsetSupport {

    @Override
    protected boolean isReadFromCatalog(Connection conn) throws SQLException {
        return false;
    }

    @Override
    public Dataframe executeOnSource(QueryScript script, ExecuteParam executeParam) throws Exception {
        if (CollectionUtils.isEmpty(executeParam.getOrders())) {
            executeParam.setOrders(Collections.singletonList(new OrderOperator()));
        }
        return super.executeOnSource(script, executeParam);
    }
}
