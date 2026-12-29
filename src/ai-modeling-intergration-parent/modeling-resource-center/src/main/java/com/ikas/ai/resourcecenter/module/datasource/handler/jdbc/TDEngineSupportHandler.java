package com.ikas.ai.resourcecenter.module.datasource.handler.jdbc;

import cn.hutool.core.util.StrUtil;
import cn.hutool.db.Entity;
import cn.hutool.db.handler.EntityHandler;
import cn.hutool.db.handler.EntityListHandler;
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
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @desc: TDEngine Handler
 * @author: wx
 * @date: 2024/4/12 17:59
 * @version: V1.0
 */
@Component
public class TDEngineSupportHandler extends AbstractJDBCHandler {

    private static final String QUERY_STABLE_SQL = "SELECT stable_name AS table_name, 'STABLE' AS table_type FROM INFORMATION_SCHEMA.ins_stables WHERE 1=1#db_name#%stable_like%";
    private static final String QUERY_TABLE_SQL = "SELECT table_name, 'TABLE' AS table_type FROM INFORMATION_SCHEMA.ins_tables WHERE 1=1#db_name#%table_like%";
    private static final String QUERY_CHILD_SQL = QUERY_TABLE_SQL + " AND stable_name is not null";
    private static final String QUERY_NORMAL_SQL = QUERY_TABLE_SQL + " AND stable_name is null";
    private static final String DEFAULT_SQL = QUERY_STABLE_SQL + " UNION ALL " + QUERY_NORMAL_SQL;

    @Override
    public List<TableInfoVO> getTables(DataSource dataSource, Connection conn, TableTypeEnum type, String key, int page, int size) {
        try (Page<TableInfoVO> list = new Page<>(page, size)) {
            String sql;
            if (type == null) {
                sql = DEFAULT_SQL;
            } else if (type == TableTypeEnum.STABLE) {
                sql = QUERY_STABLE_SQL;
            } else if (type == TableTypeEnum.CHILD) {
                sql = QUERY_CHILD_SQL;
            } else {
                sql = QUERY_NORMAL_SQL;
            }
            DBInfoDTO dbInfo = JdbcTypeEnum.getDBInfo(dataSource);
            String dbName = dbInfo == null ? "" : " AND db_name='" + dbInfo.getDb() + "'";
            String stableLike = "";
            String tableLike = "";
            if (StrUtil.isNotBlank(key)) {
                stableLike = " AND stable_name like '%" + key + "%'";
                tableLike = " AND table_name like '%" + key + "%'";
            }
            sql = sql.replace("%stable_like%", stableLike)
                    .replace("%table_like%", tableLike)
                    .replaceAll("#db_name#", dbName);
            String countSql = "SELECT COUNT(*) AS total FROM (" + sql + ")";
            Entity entity = SqlExecutor.query(conn, countSql, new EntityHandler());
            long total = entity.getLong("total");
            list.setTotal(total);
            if (total == 0) return list;
            sql = sql + " LIMIT " + ((page - 1) * size) + ", " + size;
            return SqlExecutor.query(conn, sql, rs -> {
                while (rs.next()) {
                    list.add(new TableInfoVO(rs.getString(1), rs.getString(2)));
                }
                return list;
            });
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取TDEngine数据库表信息失败", e);
        }
    }

    @Override
    public List<ColumnVO> getColNames(DataSource dataSource, Connection conn, String tableName) {
        List<ColumnVO> list = new ArrayList<>();
        try {
            String sql = "desc " + tableName;
            List<Entity> entities = SqlExecutor.query(conn, sql, new EntityListHandler());
            for (int i = 0; i < entities.size(); i++) {
                Entity entity = entities.get(i);
                String field = entity.getStr("field");
                String type = entity.getStr("type");
                TableColTypeEnum tableColTypeEnum = transferColType(type);
                list.add(new ColumnVO(field, tableColTypeEnum, type));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取列名信息异常", e);
        }
    }

    //类型转换
    private TableColTypeEnum transferColType(String type){
        TableColTypeEnum typeEnum = null;
        switch (type.toUpperCase()){
            case "TIMESTAMP":
                typeEnum = TableColTypeEnum.TIME;
                break;
            case "INT":
            case "INT UNSIGNED":
            case "UINT":
            case "BIGINT":
            case "BIGINT UNSIGNED":
            case "UBIGINT":
            case "FLOAT":
            case "DOUBLE":
            case "TINYINT":
            case "TINYINT UNSIGNED":
            case "UTINYINT":
            case "SMALLINT":
            case "SMALLINT UNSIGNED":
            case "USMALLINT":
                typeEnum = TableColTypeEnum.NUMBER;
                break;
            case "NCHAR":
            case "BINARY":
                typeEnum = TableColTypeEnum.STRING;
                break;
            default:
                typeEnum = TableColTypeEnum.OTHER;
                break;
        }
        return typeEnum;
    }

    @Override
    public List<STableTagInfoVO> tableTags(DataSource dataSource, Connection conn, String stableName) {
        try {
            DBInfoDTO dbInfo = JdbcTypeEnum.getDBInfo(dataSource);
            if (dbInfo == null || StrUtil.isBlank(dbInfo.getDb())) {
                return Collections.emptyList();
            }
            List<STableTagInfoVO> list = new ArrayList<>();
            String sql = "SELECT DISTINCT tag_name, tag_type FROM INFORMATION_SCHEMA.ins_tags WHERE db_name = ? AND stable_name = ?";
            return SqlExecutor.query(conn, sql, rs -> {
                while (rs.next()) {
                    list.add(new STableTagInfoVO(rs.getString(1), rs.getString(2)));
                }
                return list;
            }, dbInfo.getDb(), stableName);
        } catch (SQLException e) {
            throw new RuntimeException("数据源查询：获取TDEngine表标签信息失败", e);
        }
    }

    @Override
    public String support() {
        return JdbcTypeEnum.TDEngine3.name().toUpperCase();
    }

}
