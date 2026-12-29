package com.ikas.ai.resourcecenter.module.datasource.handler.jdbc;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityHandler;
import cn.hutool.db.handler.ValueListHandler;
import cn.hutool.db.sql.SqlExecutor;
import com.github.pagehelper.Page;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.TableColTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.TableTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DBInfoDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * @desc: JDBC数据源 Handler
 * @author: wx
 * @date: 2023/9/11 17:55
 * @version: V1.0
 */
public abstract class AbstractJDBCHandler implements IJDBCSupportHandler {

    @Override
    public List<List<Object>> list(DataSource dataSource, Connection conn, String tableName, long page, int size) {
        long offset = (page - 1) * size;
        StringBuilder sbf = new StringBuilder();
        sbf.append("SELECT * FROM ").append(tableName).append(" LIMIT ").append(offset).append(", ").append(size);
        try {
            return SqlExecutor.query(conn, sbf.toString(), new ValueListHandler());
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：SQL查询语句执行异常", e);
        }
    }

    @Override
    public long count(DataSource dataSource, Connection conn, String tableName) {
        StringBuilder sbf = new StringBuilder();
        sbf.append("SELECT COUNT(*) AS total FROM ").append(tableName);
        try {
            Entity entity = SqlExecutor.query(conn, sbf.toString(), new EntityHandler());
            return entity.getLong("total");
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：SQL统计语句执行异常", e);
        }
    }

    @Override
    public List<ColumnVO> getColNames(DataSource dataSource, Connection conn, String tableName) {
        try {
            String sql = "SELECT * FROM " + tableName + " LIMIT 1";
            Statement statement = conn.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            List<ColumnVO> list = new ArrayList<>(columnCount);
            for (int i = 1; i <= columnCount; i++) {
                list.add(new ColumnVO(metaData.getColumnName(i), getColType(metaData.getColumnType(i)), metaData.getColumnTypeName(i)));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取列名信息异常", e);
        }
    }

    @Override
    public List<String> getCatalogs(DataSource dataSource, Connection conn) {
        try {
            List<String> catalogs = new ArrayList<>();
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet resultSet = metaData.getCatalogs();
            while (resultSet.next()) {
                String name = resultSet.getString(1);
                if (!StrUtil.equalsAnyIgnoreCase(name, "information_schema", "performance_schema")) {
                    catalogs.add(resultSet.getString(1));
                }
            }
            return catalogs;
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取列名信息异常", e);
        }
    }

    @Override
    public List<TableInfoVO> getTables(DataSource dataSource, Connection conn, TableTypeEnum type, String key, int page, int size) {
        try (Page<TableInfoVO> tables = new Page<>(page, size)) {
            DBInfoDTO dbInfo = JdbcTypeEnum.getDBInfo(dataSource);
            String catalog = dbInfo != null ? dbInfo.getDb() : null;
            String tableLike = StrUtil.isBlank(key) ? null : "%" + key + "%";
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet rs = metaData.getTables(
                    catalog,
                    catalog,
                    tableLike,
                    new String[]{"TABLE"}
            );
            if (rs.last()) {
                tables.setTotal(rs.getRow());
                rs.beforeFirst();
            } else {
                return tables;
            }

            int offset = (page - 1) * size;
            while (0 < offset-- && rs.next()) {
                // 跳过前offset行
            }
            int count = 0;
            while (count < size && rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                tables.add(new TableInfoVO(tableName, "TABLE"));
                count++;
            }
            return tables;
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取表名称失败", e);
        }
    }

    @Override
    public List<STableTagInfoVO> tableTags(DataSource dataSource, Connection conn, String stableName) {
        return Collections.emptyList();
    }

    private static final Set<Integer> STRING_TYPE_FLAG = CollUtil.newHashSet(1, 12, -1, 2005, -15, -9, -16, 2011);

    private TableColTypeEnum getColType(int type) {
        if (2 <= type && type <= 8 || -7 <= type && type <= -5) {
            return TableColTypeEnum.NUMBER;
        }
        if (91 <= type && type <= 93 || type == 2013 || type == 2014) {
            return TableColTypeEnum.TIME;
        }
        if (STRING_TYPE_FLAG.contains(type)) {
            return TableColTypeEnum.STRING;
        }
        return TableColTypeEnum.OTHER;
    }

}
