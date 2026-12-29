package com.ikas.ai.resourcecenter.module.datasource.util;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;

/**
 * @desc: 缓存工具
 * @author: wx
 * @date: 2023/9/11 18:26
 * @version: V1.0
 */
@Component
public class CacheUtil {
    private static final Logger logger = LoggerFactory.getLogger(CacheUtil.class);

    /**
     * 数据源缓存
     */
    public static LoadingCache<Long, DataSource> DS_CACHE;

    /**
     * 数据库连接缓存
     * 后续请使用连接池方式
     */
    public static final Cache<Long, Connection> CONN_CACHE = Caffeine.newBuilder()
            .expireAfterAccess(1, TimeUnit.MINUTES)
            .maximumSize(100)
            .removalListener((key, value, cause) -> {
                if (value != null) {
                    Connection conn = (Connection) value;
                    try {
                        if (!conn.isClosed()) {
                            conn.close();
                        }
                    } catch (SQLException e) {
                        logger.error("删除缓存，关闭数据源连接异常：" + key, e);
                    }
                }
            })
            .build();

    @Resource
    public void setDataSourceDAO(DataSourceDAO dataSourceDAO) {
        DS_CACHE = Caffeine.newBuilder()
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .maximumSize(100)
                .build(dataSourceDAO::selectById);
    }

}
