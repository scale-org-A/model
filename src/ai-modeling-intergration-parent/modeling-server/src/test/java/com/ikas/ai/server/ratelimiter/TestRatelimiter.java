package com.ikas.ai.server.ratelimiter;

import com.google.common.collect.Maps;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.ratelimit.RateLimiter;
import com.ikas.ai.ratelimit.impl.SliderWindowRateLimiter;
import com.ikas.ai.server.module.model.service.ModelAppService;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 测试限流
 * @Author: qi.yilai
 * @Date: 2023/10/26 18:02
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest
@Slf4j
public class TestRatelimiter {

    // 限流器
    private Map<Long, RateLimiter> rateLimiterMap = Maps.newConcurrentMap();

    @Resource
    private RedisTemplate<String, Object> template;

    private static final String DEFAULT_RATE_LIMIT_VALUE_KEY = "app:ratelimiter:num";
    private static final String DEFAULT_RATE_LIMIT_KEY_PREFIX = "app:ratelimiter:key:prefix:";

    @Test
    public void test() {
        while (true) {
            long id = 1690968091424649227l;
            RateLimiter rateLimiter = rateLimiterMap.get(id);
            if (Objects.isNull(rateLimiter)) {
                rateLimiter = new SliderWindowRateLimiter(template, DEFAULT_RATE_LIMIT_VALUE_KEY, DEFAULT_RATE_LIMIT_KEY_PREFIX);
                RateLimiter old = rateLimiterMap.putIfAbsent(id, rateLimiter);
                if (Objects.nonNull(old)) {
                    rateLimiter = old;
                }
            }
            // 判断限流
            if (!rateLimiter.tryAcquire(String.valueOf(id))) {
                log.info("应用调用超过最大限流次数，请降低频率");
                break;
            } else {
                log.info("应用调用成功");
            }
        }
    }
}
