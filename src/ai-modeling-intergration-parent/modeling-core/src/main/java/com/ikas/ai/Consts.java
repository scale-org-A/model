package com.ikas.ai;

import java.text.DecimalFormat;

/**
 * 常用变量
 *
 * @author HXH
 */
public interface Consts {

    public static final String CHARTSET = "UTF-8";
    public static final String URL_LOGIN = "/login";
    public static final String SESSION_LOGIN = "SESSION_LOGIN";
    public static final String CONTENT_TYPE = "application/json;charset=UTF-8";

    public static final String HTTP_HEADER_TOKEN = "token";
    public static final String GATEWAY_TOKEN = "sg-token";
    public static final String GATEWAY_APPLY_USER_ID = "userId";
    public static final String JSON_RESULT_CODE = "code";
    public static final String JSON_RESULT_DATA = "data";
    public static final String JSON_RESULT_MSG = "msg";
    public static final String JSON_RESULT_RESULT = "result";
    public static final String JSON_RESULT_DESC = "desc";
    public static final String JSON_RESULT_LIST = "list";
    public static final String JSON_ATTR_DEVICE = "device";

    public static final int ON_LINE = 1;
    public static final int OFF_LINE = 0;
    public static final String HYPHEN_SEPARATOR = "-";

    // 线程池配置
    public static final String THREAD_CORE_POOL_SIZE = "app.async.executor.thread.core_pool_size";
    public static final String THREAD_MAX_POOL_SIZE = "app.async.executor.thread.max_pool_size";
    public static final String THREAD_KEEP_ALIVE_SECONDS = "app.async.executor.thread.keep_alive_seconds";
    public static final String THREAD_QUEUE_CAPACITY = "app.async.executor.thread.queue_capacity";
    public static final String THREAD_NAME_PREFIX = "app.async.executor.thread.name_prefix";

    public static final String HTTP_CONNECT_TIME_OUT = "app.http.connect-time-out";
    public static final String EVENT_STORE_MYSQL = "1";
    public static final String EVENT_STORE_ES = "2";
    public static final String URI_REGISTER = "/access/register";
    public static final String URI_UNREGITER = "/access/unregister";
    public static final String URI_KEEPALIVE = "/access/keepalive";
    public static final String URI_ALARM = "/access/alarm";
    public static final String URI_DATA = "/access/data";
    public static final String URI_DEVICE = "/access/device";
    public static final String URI_DEVICE_STATE = "/access/device/state";
    public static final String DATA_STORE_TYPE = "data_store_type";

    public static final String USER_ADMIN = "admin";

    public static final String REDIS_HOST_DEVICECACHE = "spring.redis.host";
    public static final String REDIS_PORT_DEVICECACHE = "spring.redis.port";
    public static final String REDIS_DATABASE_DEVICECACHE = "spring.redis.database";

    // kafka生产者配置
    public static final String KAFKA_PRODUCER_BOOTSTRAPSERVERS = "spring.kafka.producer.bootstrap-servers";
    public static final String KAFKA_PRODUCER_RETRIES = "spring.kafka.producer.retries";
    public static final String KAFKA_PRODUCER_ACKS = "spring.kafka.producer.acks";
    public static final String KAFKA_PRODUCER_BATCHSIZE = "spring.kafka.producer.batch-size";
    public static final String KAFKA_PRODUCER_MAXREQUESTSIZE = "spring.kafka.producer.max-request-size";
    public static final String KAFKA_PRODUCER_LINGERMS = "spring.kafka.producer.linger-ms";
    public static final String KAFKA_PRODUCER_BUFFERMEMORY = "spring.kafka.producer.buffer-memory";
    public static final String KAFKA_PRODUCER_REQUESTTIMEOUTMS = "spring.kafka.producer.request-timeout-ms";
    public static final String KAFKA_PRODUCER_COMPRESSION_LZ4 = "lz4";
    public static final String KAFKA_PRODUCER_BATCHCOUNT = "spring.kafka.producer.batch-count";
    public static final String KAFKA_TOPIC_DEVICESTATE = "spring.kafka.producer.topic.devicestate";
    public static final String KAFKA_TOPIC_PERFORMANCE = "spring.kafka.producer.topic.performance";
    public static final String KAFKA_TOPIC_LOGDATA = "spring.kafka.producer.topic.logdata";

    // ES配置
    public static final String ES_SERVERS = "spring.elasticsearch.servers";
    public static final String ES_SCHEMA = "spring.elasticsearch.schema";
    public static final String ES_CLIENT_IOTHREAD_COUNT = "spring.elasticsearch.client.io-thread-count";
    public static final String ES_CLIENT_MAXCONNECT = "spring.elasticsearch.client.max-connect";
    public static final String ES_CLIENT_MAXCONN_PERROUTE = "spring.elasticsearch.client.max-connect-per-route";
    public static final String ES_CLIENT_CONNECT_TIMEOUT = "spring.elasticsearch.client.connect-time-out";
    public static final String ES_CLIENT_SOCKET_TIMEOUT = "spring.elasticsearch.client.socket-time-out";
    public static final String ES_CLIENT_CONNECTION_REQUEST_TIMEOUT = "spring.elasticsearch.client.connection-request-time-out";
    public static final String ES_CLIENT_MAXRETRY_TIMEOUT = "spring.elasticsearch.client.max-retry-time-out";

    // 数据更新类型
    public static final String DATAUPDATE_STATISTICS = "statistics";

    // Redis配置
    public static final String REDIS_LETTUCE_POOL_MAXACTIVE = "spring.redis.lettuce.pool.max-active:8"; // 连接池的最大连接数(负值无限制)
    public static final String REDIS_LETTUCE_POOL_MAXIDLE = "spring.redis.lettuce.pool.max-idle:8"; // 连接池的最大空闲数
    public static final String REDIS_LETTUCE_POOL_MAXWAIT = "spring.redis.lettuce.pool.max-wait:-1"; // 连接池最大等待时间(负值无限制)
    public static final String REDIS_LETTUCE_POOL_MINIDLE = "spring.redis.lettuce.pool.min-idle:0"; // 连接池的最小空闲数
    public static final String REDIS_HOST = "spring.redis.host";
    public static final String REDIS_PASSWORD = "spring.redis.password";
    public static final String REDIS_PORT = "spring.redis.port";
    public static final String REDIS2_HOST = "spring.redis2.host";
    public static final String REDIS2_PASSWORD = "spring.redis2.password";
    public static final String REDIS2_PORT = "spring.redis2.port";

    /**
     * redis-OK
     */
    public static final String OK = "OK";

    /**
     * redis过期时间，以秒为单位，一分钟
     */
    public static final int EXRP_MINUTE = 60;

    /**
     * redis过期时间，以秒为单位，一小时
     */
    public static final int EXRP_HOUR = 60 * 60;

    /**
     * redis过期时间，以秒为单位，一天
     */
    public static final int EXRP_DAY = 60 * 60 * 24;

    /**
     * redis-key-前缀-shiro:login:
     */
    public static final String PREFIX_SHIRO_LOGIN = "shiro:login:";

    /**
     * redis-key-前缀-shiro:cache:
     */
    public static final String PREFIX_SHIRO_CACHE = "shiro:cache:";

    /**
     * redis-key-前缀-shiro:access_token:
     */
    public static final String PREFIX_SHIRO_ACCESS_TOKEN = "shiro:access_token:";

    /**
     * redis-key-前缀-shiro:refresh_token:
     */
    public static final String PREFIX_SHIRO_REFRESH_TOKEN = "shiro:refresh_token:";

    /**
     * redis-key-前缀-shiro:refresh_token:transition:
     */
    public static final String PREFIX_SHIRO_REFRESH_TOKEN_TRANSITION = "shiro:refresh_token_transition:";


    /**
     * JWT-account:
     */
    public static final String ACCOUNT = "account";

    /**
     * JWT-currentTimeMillis:
     */
    public static final String CURRENT_TIME_MILLIS = "currentTimeMillis";

    /**
     * PASSWORD_MIN_LEN
     */
    public static final Integer PASSWORD_MIN_LEN = 6;

    /**
     * TOKEN
     */
    public static final String TOKEN = "token";



    DecimalFormat DOUBLE_FORMAT = new DecimalFormat("#.##");
}
