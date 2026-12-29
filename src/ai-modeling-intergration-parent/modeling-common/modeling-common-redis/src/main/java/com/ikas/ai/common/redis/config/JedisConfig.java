package com.ikas.ai.common.redis.config;

import com.ikas.ai.common.redis.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

/**
 * Jedis配置，项目启动注入JedisPool
 * http://www.cnblogs.com/GodHeng/p/9301330.html
 */
@Slf4j
@AutoConfiguration
@ConditionalOnProperty(prefix = "spring.redis", name = "enable", havingValue = "true")
public class JedisConfig {


    @Value("${spring.redis.host}")
    private String host;
    @Value("${spring.redis.port:6379}")
    private int port;
    @Value("${spring.redis.password:null}")
    private String password;
    @Value("${spring.redis.timeout:2000}")
    private int timeout;
    @Value("${spring.redis.jedis.pool.max-active:500}")
    private int maxActive;
    @Value("${spring.redis.jedis.pool.max-wait:3000}")
    private int maxWait;
    @Value("${spring.redis.jedis.pool.max-idle:20}")
    private int maxIdle;
    @Value("${spring.redis.jedis.pool.min-idle:10}")
    private int minIdle;

    @Bean
    public JedisPool redisPoolFactory() {
        try {
            JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
            jedisPoolConfig.setMaxIdle(maxIdle);
            jedisPoolConfig.setMaxWaitMillis(maxWait);
            jedisPoolConfig.setMaxTotal(maxActive);
            jedisPoolConfig.setMinIdle(minIdle);
            // 密码为空设置为null
            if (StringUtils.isBlank(password)) {
                password = null;
            }
            JedisPool jedisPool = new JedisPool(jedisPoolConfig, host, port, timeout, password);
            log.info("Init JedisPool success, address {}:{}", host, port);
            return jedisPool;
        } catch (Exception e) {
            log.error("Init JedisPool throw exception:{}", e.getMessage());
        }
        return null;
    }

    /**
     * Redisson相关配置
     * <p>
     * Can see https://github.com/redisson/redisson
     *
     * @return redisson
     */
    @Bean
    public RedissonClient redisson() {
        // 1. Create config object
        Config config = new Config();
        SingleServerConfig servers = config.useSingleServer();
        servers.setAddress("redis://" + host + ":" + port);
        servers.setPassword(password);
        // 2. Create Redisson instance
        RedissonClient client = Redisson.create(config);
        RedisUtil.setRedisson(client);
        return client;
    }

}
