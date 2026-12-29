package com.ikas.ai.server.module.data.service;

import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * @author hu.bowei@ikasinfo.com
 * @date 2023-01-05- 16:39
 */
@Slf4j
public class DataSourceLoop {

    private static Map<Long, Long> copyDataPOOL = Maps.newConcurrentMap();

    public static void put(Long datasourceId) {
        copyDataPOOL.put(datasourceId, Thread.currentThread().getId());
    }

    public static Long get(Long datasourceId) {
        return copyDataPOOL.get(datasourceId);
    }

    public static void remove(Long datasourceId) {
        copyDataPOOL.remove(datasourceId);
    }
}
