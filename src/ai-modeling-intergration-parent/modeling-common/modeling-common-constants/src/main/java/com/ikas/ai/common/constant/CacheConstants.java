package com.ikas.ai.common.constant;

/**
 * @author: dbh
 * @date: 2019-06-14
 * @description: 缓存常量
 */
public class CacheConstants {

	/**
	 * 权限缓存前缀
	 */
	public final static String LOGIN_TOKEN_KEY = "modeling:sys:login:tokens:";

	/**
	 * 字典信息缓存（含禁用的字典项）
	 */
    public static final String SYS_DICT_CACHE = "modeling:sys:cache:dict:";

	/**
	 * 权限缓存
	 */
	public static final String PREFIX_AUTHORIZATION_CACHE = "modeling:sys:authorization:cache:";
	/**
	 * 菜单缓存
	 */
    public static final String PREFIX_MENU_CACHE = "modeling:sys:menu:cache:";


	/**
	 * 数据权限配置缓存
	 */
    public static final String SYS_DATA_PERMISSIONS_CACHE = "modeling:sys:permission:datarules";


	/**
	 * 全部部门ids缓存
	 */
	public static final String SYS_DEPART_IDS_CACHE = "modeling:sys:cache:depart:allids";


	/**
	 * 字典信息缓存
	 */
	public static final String SYS_DYNAMICDB_CACHE = "modeling:sys:cache:dbconnect:dynamic:";

	/**
	 * gateway路由缓存
	 */
	public static final String GATEWAY_ROUTES = "modeling:sys:cache:cloud:gateway_routes";


	/**
	 * 登录账户密码错误次数 redis key
	 */
	public final static String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

	public final static String WEBSOCKET_MSG = "ws_msg";

	public static final String GLOBAL_REDIS_TOPIC = "global_redis_topic";

	public final static String RESOURCE_USE_PREFIX = "modeling:resource:list:";


}
