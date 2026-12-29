package com.ikas.ai.server.module.dataprovider.optimize;

import org.apache.commons.collections4.map.LRUMap;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class DefaultLockFactory {
    private static final Map<String, ReentrantLock> LOCK_MAP = Collections.synchronizedMap(new LRUMap<>(1000));

    public static ReentrantLock getLock(String taskKey) {
        synchronized (taskKey.intern()) {
            if (LOCK_MAP.containsKey(taskKey)) {
                return LOCK_MAP.get(taskKey);
            } else {
                ReentrantLock reentrantLock = new ReentrantLock(true);
                LOCK_MAP.put(taskKey, reentrantLock);
                return reentrantLock;
            }
        }
    }
}
