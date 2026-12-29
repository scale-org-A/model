package com.ikas.ai.resourcecenter.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/11/1 14:25
 * @version: V1.0
 */
public class ThreadPoolUtil {
    private static final Logger logger = LoggerFactory.getLogger(ThreadPoolUtil.class);
    private static final int CPU_SIZE = Runtime.getRuntime().availableProcessors();
    private static final int CORE_POOL_SIZE = 4 > CPU_SIZE / 2 ? CPU_SIZE : CPU_SIZE / 2;
    public static final ThreadPoolExecutor DEFAULT_EXECUTOR = new ThreadPoolExecutor(CORE_POOL_SIZE, CPU_SIZE * 2, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), new DefaultThreadFactory());


    static class DefaultThreadFactory implements ThreadFactory {
        private static final AtomicInteger poolNumber = new AtomicInteger(1);
        private final ThreadGroup group;
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix;
        private final Thread.UncaughtExceptionHandler handler = (t, e) -> logger.error("ThreadPoolUtil处理异常：", e);

        DefaultThreadFactory() {
            SecurityManager s = System.getSecurityManager();
            group = (s != null) ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
            namePrefix = "RC_Thread_" + poolNumber.getAndIncrement() + "_";
        }

        public Thread newThread(Runnable r) {
            Thread t = new Thread(group, r, namePrefix + threadNumber.getAndIncrement(), 0);
            if (t.isDaemon()) t.setDaemon(false);
            if (t.getPriority() != Thread.NORM_PRIORITY) t.setPriority(Thread.NORM_PRIORITY);
            t.setUncaughtExceptionHandler(handler);
            return t;
        }
    }
}
