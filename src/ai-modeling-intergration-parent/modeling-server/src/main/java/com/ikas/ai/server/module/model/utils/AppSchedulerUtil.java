package com.ikas.ai.server.module.model.utils;

import java.util.Map;
import java.util.concurrent.*;

/**
 * @author: xu.yi
 * @create time: 2024/3/28
 * @Description: TODO
 */
public class AppSchedulerUtil  {
    private static TimeUnit unit = TimeUnit.SECONDS;
    private static ScheduledThreadPoolExecutor scheduledExecutor;
    private static ExecutorService workerPool = Executors.newFixedThreadPool(10);

    private static Map<Long, ScheduledFuture<?>> appTaskFutureMap = new ConcurrentHashMap<>();

    static {
        scheduledExecutor = new ScheduledThreadPoolExecutor(30);
        scheduledExecutor.setRemoveOnCancelPolicy(true);
    }

    public static void addTaskAsFixedRate(Long appId, Runnable runnable, long period) {
        Runnable periodicTask = () -> {
            workerPool.submit(runnable);
        };
        ScheduledFuture<?> scheduledFuture = scheduledExecutor.scheduleAtFixedRate(periodicTask, 0, period, unit);
        appTaskFutureMap.put(appId, scheduledFuture);
    }

    public static void removeTask(Long appId) {
        ScheduledFuture<?> scheduledFuture = appTaskFutureMap.remove(appId);
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
        }
    }
}