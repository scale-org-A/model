package com.ikas.ai.common.constant;

/**
 * 常量定义类
 */
public class AppConsts {
    /**
     * 系统超级管理员
     */
    public final static String ROOT = "admin";

    /**
     * token标志
     */
    public final static String TOKEN = "token";

    /**
     * 验证码key前缀
     */
    public final static String CAPTCHA_KEY = "captcha:";

    /**
     * 设置redis key 5分钟后失效
     */
    public final static int CAPTCHA_KEY_TIMEOUT = 5 * 60;

    /**
     * token过期时间-7天失效
     */
    public final static int TOKEN_EXPIRE_WEEK = 3600 * 24 * 7;

    /**
     * 文件访问路径前缀
     */
    public final static String USER_UPLOAD_PATH_PREFIX = "/api/static";

    /**
     * 生产环境是否从cookie获取token  on:是 off：否
     */
    public final static String ON = "on";

    /**
     * 后门验证码-线上环境需关掉
     */
    public final static String IKAS_CODE = "ikas";

    /**
     * canal redis缓存前缀
     */
    public final static String CANAL_CACHE_PREFIX = "canal:cache:";

    /**
     * 菜单权限-redis缓存前缀
     */
    public final static String MENU_CACHE_PREFIX = "menu:cache:";

    /**
     * 操作权限-redis缓存前缀
     */
    public final static String PERM_CACHE_PREFIX = "permission:cache:";

    /**
     * 设备数据上报状态标志
     */
    public final static String DEVICE_STATE_PREFIX = "device:state:";
    /**
     * echarts缓存标志
     */
    public final static String ECHART_CACHE_PREFIX = "echart:cache:";

    /***
     *  redis更新字段
     */
    public final static String UPDATE_COLOUM = "id";

    /***
     *  分页当前页
     */
    public final static String PAGE = "page";

    /***
     *  分页每页显示条数
     */
    public final static String SIZE = "size";

    /**
     * 登录错误次数key
     */
    public static final String LOGIN_FAIL = "failcount";

    /**
     * 登录出现错误次数-出现验证码
     */
    public static final int LOGIN_FAIL_NUM = 3;

    /**
     * 数据集导入三种方式
     */
    public static final String FILE = "file";
    public static final String DB = "db";
    public static final String HTTP = "http";

    /**
     * echarts图表分类
     */
    public static final String LINE = "line";
    //柱状图
    public static final String BAR = "bar";
    //饼图
    public static final String PIE = "pie";
    //散点图
    public static final String SCATTER = "scatter";


}
