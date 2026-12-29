package com.ikas.ai.filesystem.minio.util;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class DistributedLock {

    private final StringRedisTemplate redisTemplate;
    private final String LOCK_KEYPRE_FIX = "file_upload_lock_";

    public DistributedLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 尝试获取锁
     * @param key 锁的key
     * @param leaseTime 超时时间，单位为毫秒
     * @param timeout 尝试获取锁的超时时间，单位为毫秒
     * @return 是否成功获取锁
     */
    public boolean tryLock(String key, long leaseTime, long timeout) {
        String lockKey = LOCK_KEYPRE_FIX + key;
        long end = System.currentTimeMillis() + timeout;
        while (System.currentTimeMillis() < end) {
            // 尝试获取锁，设置锁的超时时间
            if (redisTemplate.opsForValue().setIfAbsent(lockKey, "locked", leaseTime, TimeUnit.MILLISECONDS)) {
                return true;
            }
            try {
                Thread.sleep(100); // 防止CPU空转
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for lock", e);
            }
        }
        return false;
    }

    /**
     * 释放锁
     * @param key 锁的key
     */
    public void releaseLock(String key) {
        String lockKey = LOCK_KEYPRE_FIX + key;
        // 删除锁
        redisTemplate.delete(lockKey);
    }
}