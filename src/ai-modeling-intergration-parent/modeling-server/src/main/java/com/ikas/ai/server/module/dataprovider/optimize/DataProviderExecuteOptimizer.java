package com.ikas.ai.server.module.dataprovider.optimize;

import com.ikas.ai.common.dataprovider.model.*;
import com.ikas.ai.common.redis.utils.RedisUtil;
import org.apache.commons.collections4.map.LRUMap;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public abstract class DataProviderExecuteOptimizer {

    private final Map<String, Dataframe> TEMP_RESULT = new LRUMap<>(100);

    public Dataframe runOptimize(String queryKey, DataProviderSource source, QueryScript queryScript, ExecuteParam param) throws Exception {

        ReentrantLock lock = DefaultLockFactory.getLock(queryKey);

        Dataframe dataframe;
        try {
            lock.lock();
            if (TEMP_RESULT.containsKey(queryKey)) {
                if (lock.getQueueLength() == 0) {
                    return TEMP_RESULT.remove(queryKey);
                } else {
                    return TEMP_RESULT.get(queryKey);
                }
            }
            dataframe = run(source, queryScript, param);
            if (lock.getQueueLength() > 0) {
                TEMP_RESULT.put(queryKey, dataframe);
            }
            return dataframe;
        } finally {
            lock.unlock();
        }
    }

    public Dataframe getFromCache(String queryKey) {
        try {
            Object cache = RedisUtil.get(queryKey);
            if (cache != null) {
                return (Dataframe)cache;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void setCache(String queryKey, Dataframe dataframe, int cacheExpires) {
        try {
            RedisUtil.set(queryKey, dataframe, cacheExpires);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public abstract Dataframe run(DataProviderSource source, QueryScript queryScript, ExecuteParam param) throws Exception;


    public abstract Map<String, Column> parseSchema(String str);

    public abstract List<Column> readCKTableColumns(String tableName);
}
