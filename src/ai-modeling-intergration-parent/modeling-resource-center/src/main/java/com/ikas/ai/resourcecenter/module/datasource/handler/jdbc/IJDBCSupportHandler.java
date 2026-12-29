package com.ikas.ai.resourcecenter.module.datasource.handler.jdbc;

import com.ikas.ai.resourcecenter.module.datasource.enums.TableTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;

import java.sql.Connection;
import java.util.List;

/**
 * @desc: 数据库 handler
 * @author: wx
 * @date: 2023/9/11 17:52
 * @version: V1.0
 */
public interface IJDBCSupportHandler {

    List<List<Object>> list(DataSource dataSource, Connection conn, String tableName, long page, int size);

    long count(DataSource dataSource, Connection conn, String tableName);

    List<ColumnVO> getColNames(DataSource dataSource, Connection conn, String tableName);

    List<String> getCatalogs(DataSource dataSource, Connection conn);

    List<TableInfoVO> getTables(DataSource dataSource, Connection conn, TableTypeEnum type, String key, int page, int size);

    List<STableTagInfoVO> tableTags(DataSource dataSource, Connection conn, String stableName);

    String support();

}
