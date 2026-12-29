package com.ikas.ai.ratelimit.impl;

import com.google.common.collect.Lists;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.ratelimit.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

/**
 * @Description: 使用redis实现窗口滑动进行限流
 *
 * @Author: qi.yilai
 * @Date: 2023/10/17 10:49
 * @Version: 1.0.0
 **/
@Slf4j
public class SliderWindowRateLimiter implements RateLimiter {
    private static final String DEFAULT_RATE_LIMIT_VALUE_KEY = "app:ratelimiter:num";
    private static final String DEFAULT_RATE_LIMIT_KEY_PREFIX = "app:ratelimiter:key:prefix:";

    /**
     * lua脚本
     */
    private static final String SCRIPT_CONTENT =
            "-- 传入参数：\n"                                                                 +
            "-- KEYS[1] - zset 的key\n"                                                      +
            "-- KEYS[2] - 限流hash 的key\n"                                                   +
            "-- KEYS[3] - 限流hash里某个key\n"                                                 +
            "-- ARGV[1] - 当前时间(分数1)\n"                                                   +
            "-- ARGV[2] - 1s前的时间(分数2)\n"                                                 +
            "-- 删除小于指定分数的所有元素\n"                                                    +
            "                          \n"                                                    +
            "local limit = redis.call('HGET', KEYS[2], KEYS[3])\n"                            +
            "redis.call('ZREMRANGEBYSCORE', KEYS[1], '-inf', ARGV[2])\n"                      +
            "local count = redis.call('ZCARD', KEYS[1])"                                      +
            "if count < tonumber(limit) then\n"                                               +
            "    redis.call('ZADD', KEYS[1], ARGV[1], 0)\n"                                   +
            "    return 1\n"                                                                  +
            "end\n"                                                                           +
            "return 0\n";

    private String rateLimitValueKey;
    private String rateLimitKeyPrefix;

    private RedisTemplate<String, Object> template;
    private RedisScript<Long> redisScript = new DefaultRedisScript<>(SCRIPT_CONTENT, Long.class);

    public SliderWindowRateLimiter(RedisTemplate<String, Object> template, String rateLimitValueKey, String rateLimitKeyPrefix) {
        this.template = template;
        this.rateLimitValueKey = rateLimitValueKey;
        this.rateLimitKeyPrefix = rateLimitKeyPrefix;
        if (Boolean.FALSE.equals(template.hasKey(DEFAULT_RATE_LIMIT_VALUE_KEY))) {
            throw new BusinessException("限流参数不存在，请重新启用应用初始化QPS参数");
        }
    }

    public SliderWindowRateLimiter(RedisTemplate<String, Object> template) {
        this(template, DEFAULT_RATE_LIMIT_VALUE_KEY, DEFAULT_RATE_LIMIT_KEY_PREFIX);
    }

    @Override
    public boolean tryAcquire(String key) {
        long current = System.currentTimeMillis();
        long result = template.execute(redisScript, Lists.newArrayList(rateLimitKeyPrefix + key, rateLimitValueKey, key), current, current - 1000);
        log.info("result={}", result);
        if (result == 1) {
            return true;
        }
        return false;
    }
}
