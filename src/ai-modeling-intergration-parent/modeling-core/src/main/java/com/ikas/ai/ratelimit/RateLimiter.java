package com.ikas.ai.ratelimit;

/**
 * @Description: 限流器
 * @Author: qi.yilai
 * @Date: 2023/10/17 10:46
 * @Version: 1.0.0
 **/
public interface RateLimiter {

    /**
     * 判断能否获取访问
     *
     * @param key
     * @return
     */
    boolean tryAcquire(String key);
}
