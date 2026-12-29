package com.ikas.ai.resourcecenter.module.mete.handler.jdbc;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.utils.DataPointUtil;
import org.springframework.stereotype.Component;

/**
 * @desc: Presto
 * @author: wx
 * @date: 2023/8/3 9:49
 * @version: V1.0
 */
@Component
public class PrestoDBHandler extends AbstractDBHandler {


    @Override
    public String support() {
        return JdbcTypeEnum.Presto.name();
    }

    @Override
    protected String getMappingTable(Mete mete, DataSource dataSource) {
        String tableName = DataPointUtil.getTableName(mete);
        if (StrUtil.isBlank(tableName)) {
            JSONObject object = JSONObject.parseObject(dataSource.getConfig());
            String catalogName = object.getString("catalogName");
            String databaseName = mete.getDatabaseName();
            StringBuilder sbf = new StringBuilder();
            if (StrUtil.isNotBlank(catalogName)) {
                sbf.append(catalogName).append(".");
            }
            if (StrUtil.isNotBlank(databaseName)) {
                sbf.append("\"").append(databaseName).append("\".");
            }
            sbf.append(mete.getMeteCode());
            return sbf.toString();
        }
        return tableName;
    }

}
