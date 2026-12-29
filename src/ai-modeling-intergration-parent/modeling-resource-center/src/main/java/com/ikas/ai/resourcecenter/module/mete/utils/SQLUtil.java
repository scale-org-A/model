package com.ikas.ai.resourcecenter.module.mete.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.db.handler.ValueListHandler;
import cn.hutool.db.sql.SqlExecutor;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.utils.ConstUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2024/4/17 11:07
 */
@SuppressWarnings("all")
public class SQLUtil {

    protected static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String getQuerySQLByTagType(Mete mete, DataPointDataQueryDTO dto, int pageSize) {
        String timeColumn = "`" + mete.getTimeColumn() + "`";
        String dataColumn = "`" + DataPointUtil.getDataColumn(mete) + "`";
        String tableName = DataPointUtil.getTableName(mete);
        String tagField = mete.getTagField();
        Integer interval = dto.getInterval();
        boolean flag = interval != null && interval > 0;
        StringBuilder sbf = new StringBuilder();
        if (flag) {
            sbf.append("SELECT _wstart as ").append(timeColumn).append(", FIRST(").append(dataColumn).append(") as ").append(dataColumn).append(" FROM ").append(tableName);
        } else {
            sbf.append("SELECT ").append(timeColumn).append(", ").append(dataColumn).append(" FROM ").append(tableName);
        }
        sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        sbf.append(" AND ").append(timeColumn).append(" < '").append(dto.getEndTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        sbf.append(" AND ").append(tagField).append(" = '").append(mete.getSourcePoint()).append("'");
        if (flag) {
            sbf.append(" INTERVAL(").append(interval).append("s) FILL(NULL)");
        }
        appendLimit(sbf, dto, pageSize);
        return sbf.toString();
    }

    public static String getQuerySQLTDEngine(Mete mete, DataPointDataQueryDTO dto, int pageSize) {
        StringBuilder sbf = new StringBuilder();
        String timeColumn = "`" + mete.getTimeColumn() + "`";
        String dataColumn = "`" + DataPointUtil.getDataColumn(mete) + "`";
        String tableName = DataPointUtil.getTableName(mete);
        if(dto.getInterval() != null){
            sbf.append("SELECT FIRST(").append(timeColumn).append(") as ").append(timeColumn).append(", FIRST(").append(dataColumn).append(") as ").append(dataColumn).append(" FROM ").append(tableName);
            sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
            sbf.append(" AND ").append(timeColumn).append(" < '").append(dto.getEndTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
            sbf.append(" INTERVAL(").append(dto.getInterval()).append("s)");
        } else {
            sbf.append("SELECT ").append(timeColumn).append(", ").append(dataColumn).append(" FROM ").append(tableName);
            sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
            sbf.append(" AND ").append(timeColumn).append(" < '").append(dto.getEndTime().format(ConstUtil.DATE_TIME_FORMATTER)).append("'");
        }
        appendLimit(sbf, dto, pageSize);
        return sbf.toString();
    }

    private static void appendLimit(StringBuilder sbf, DataPointDataQueryDTO dto, int pageSize) {
        long offset = dto.getOffset();
        int size = pageSize;
        if (dto.getPage() != null && dto.getSize() != null) {
            offset = (dto.getPage() - 1) * dto.getSize();
            size = dto.getSize();
        }
        sbf.append(" LIMIT ").append(offset).append(", ").append(size);
    }

    public static String getQuerySQL(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto, int pageSize) {
        Mete meteOne = metes.get(0);
        StringBuilder sbf = new StringBuilder();
        String timeColumn = "`" + meteOne.getTimeColumn() + "`";
        sbf.append("SELECT ").append(timeColumn);
        for (Mete mete : metes) {
            sbf.append(", `").append(getMappingColumn(mete, dataSource)).append("`");
        }
        String mappingTable = "";
        if (StrUtil.equalsIgnoreCase(dataSource.getSubType(), "PRESTO")) {
            mappingTable = getMappingTablePresto(meteOne, dataSource);
        } else {
            mappingTable = getMappingTable(meteOne, dataSource);
        }
        sbf.append(" FROM ").append(mappingTable);
        if (dto.getStartTime() != null) {
            sbf.append(" WHERE ").append(timeColumn).append(" >= '").append(dto.getStartTime().format(FORMATTER)).append("'");
        }
        if (dto.getEndTime() != null) {
            if (dto.getStartTime() != null) {
                sbf.append(" AND ").append(timeColumn).append(" < '").append(dto.getEndTime().format(FORMATTER)).append("'");
            } else {
                sbf.append(" WHERE ").append(timeColumn).append(" < '").append(dto.getEndTime().format(FORMATTER)).append("'");
            }
        }
        long offset = dto.getOffset();
        int size = pageSize;
        if (dto.getPage() != null && dto.getSize() != null) {
            offset = (dto.getPage() - 1) * dto.getSize();
            size = dto.getSize();
        }
        sbf.append(" ORDER BY ").append(timeColumn).append(" ASC LIMIT ").append(offset).append(", ").append(size);
        return sbf.toString();
    }

    public static String getMappingColumn(Mete mete, DataSource dataSource) {
        return DataPointUtil.getDataColumn(mete);
    }

    public static String getMappingTablePresto(Mete mete, DataSource dataSource) {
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

    public static String getMappingTable(Mete mete, DataSource dataSource) {
        return DataPointUtil.getTableName(mete);
    }

}
