package com.ikas.ai.resourcecenter.module.datasource.handler;

import cn.hutool.core.util.StrUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.handler.jdbc.IJDBCSupportHandler;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.STableTagQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * @desc: 数据库数据源 Handler
 * @author: wx
 * @date: 2023/9/11 17:22
 * @version: V1.0
 */
@Component
public class DBDataSourceHandler implements IDataSourceHandler, ApplicationContextAware {

    private final Map<String, IJDBCSupportHandler> handlers = new HashMap<>();

    @Override
    public List<List<Object>> list(DataSource dataSource, DataSourceDataQueryDTO dto) {
        if (StrUtil.isBlank(dto.getTable())) {
            throw new BusinessException("数据源查询失败: 数据库表名称不能为空");
        }
        return callHandler(dataSource, (conn, handler) -> handler.list(dataSource, conn, dto.getTable(), dto.getPage(), dto.getSize()));
    }

    @Override
    public long count(DataSource dataSource, DataSourceDataQueryDTO dto) {
        return callHandler(dataSource, (conn, handler) -> handler.count(dataSource, conn, dto.getTable()));
    }

    @Override
    public List<ColumnVO> title(DataSource dataSource, String tableName) {
        return callHandler(dataSource, (conn, handler) -> handler.getColNames(dataSource, conn, tableName));
    }

    @Override
    public List<TableInfoVO> tables(DataSource dataSource, TableQueryDTO dto) {
        return callHandler(dataSource, (conn, handler) -> handler.getTables(dataSource, conn, dto.getType(), dto.getKey(), dto.getPage(), dto.getSize()));
    }

    @Override
    public List<STableTagInfoVO> tableTags(DataSource dataSource, STableTagQueryDTO dto) {
        return callHandler(dataSource, (conn, handler) -> handler.tableTags(dataSource, conn, dto.getStableName()));
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.JDBC;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        Map<String, IJDBCSupportHandler> handlerMap = applicationContext.getBeansOfType(IJDBCSupportHandler.class);
        handlerMap.forEach((k, v) -> handlers.put(v.support(), v));
    }

    private <T> T callHandler(DataSource dataSource, BiFunction<Connection, IJDBCSupportHandler, T> function) {
        String type = dataSource.getSubType();
        IJDBCSupportHandler handler = handlers.get(type.toUpperCase());
        if (handler == null) {
            handler = handlers.get("JDBC");
        }
        try (Connection connection = DSUtil.getConnection(dataSource)) {
            return function.apply(connection, handler);
        } catch (SQLException e) {
            throw new BusinessException("获取数据库连接异常：" + dataSource.getId());
        }
    }
}
