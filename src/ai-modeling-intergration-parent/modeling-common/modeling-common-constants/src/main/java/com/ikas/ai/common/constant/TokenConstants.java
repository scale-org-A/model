package com.ikas.ai.common.constant;

/**
 * Token的Key常量
 * @author dbh
 */
public class TokenConstants {
    /**
     * 缓存有效期，默认720（分钟）
     */
    public final static long EXPIRATION = 720;

    /**
     * 缓存刷新时间，默认120（分钟）
     */
    public final static long REFRESH_TIME = 120;

    /**
     * 设置redis key 5分钟后失效
     */
    public final static int CAPTCHA_KEY_TIMEOUT = 5 * 60;

    /**
     * token过期时间-7天失效
     */
    public final static int TOKEN_EXPIRE_WEEK = 3600 * 24 * 7;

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
     * JWT-currentTimeMillis:
     */
    public static final String CURRENT_TIME_MILLIS = "currentTimeMillis";

    /**
     * account自定义标志
     */
    public static final String ACCOUNT = "account";
    /**
     * 令牌自定义标识
     */
    public static final String AUTHENTICATION = "Authorization";
    /**
     * appkey
     */
    public static final String APPKEY = "appKey";
    /**
     * appSecret
     */
    public static final String APPSECRET = "appSecret";

    /**
     * 令牌前缀
     */
    public static final String PREFIX = "Bearer ";

    /**
     * 系统管理员
     */
    public static final String ADMIN = "root";
    /**
     * 系统管理员租户ID
     */
    public static final Long USER_TENANT_ID_VALUE = 999999L;


}
