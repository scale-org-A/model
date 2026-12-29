package com.ikas.ai.common.constant;

import java.text.DecimalFormat;

/**
* @Description: com.ikas.ai.common.constant.GlobalConstants
* @author: dbh
* @date: 2020/01/01 16:01
*/
public class GlobalConstants {

    /**
     * Inner Server invoke Flag
     */
    public static String INNER = "inner-invoke";
    /**
     * 业务处理器beanName传递参数
     */
    public static final String HANDLER_NAME = "handlerName";
    /**
     * 路由刷新触发器
     */
    public static final String LODER_ROUDER_HANDLER = "loderRouderHandler";

    /**
     * redis消息通道名称
     */
    public static final String REDIS_TOPIC_NAME="redis_topic_";

    /**
     * 生产环境是否从cookie获取token  on:是 off：否
     */
    public final static Boolean ON = true;

    /**
     * 状态(0无效1有效2删除)
     */
    public static Integer STATUS_0 = 0;
    public static Integer STATUS_1 = 1;
    public static Integer STATUS_2 = 2;
    public static Integer STATUS_3 = 3;
    public static Integer STATUS_4 = 4;
    //销毁
    public static Integer STATUS_99 = 99;


    /**
     * 文件访问路径
     */
    public static final String VIEW_FILE_URL = "/static";

    /**
     * 金额格式
     */
    public static final DecimalFormat DOUBLE_FORMAT = new DecimalFormat("#.##");

    /**
     * 用户登录相关
     */
    public static final String URL_LOGIN = "/login";

    public static final String LOGIN_USER_KEY = "SESSION_LOGIN_USER";

    public static final String USER_PWD_PUBLICKEY_PREFIX = "USER_PWD_PUBLICKEY:";

    public static final String LOGIN_USER_TENANT_ID = "tenantId";

    public static final String LOCAL_IP_MDC_KEY = "localIp";

    public static final String USER_ID_KEY = "userId";

    public static final String USER_NAME_KEY = "userName";

    public static final String JSON_RESULT_CODE = "code";

    /**
     * 部门编码
     */
    public static final String DEPART = "org_num_role";


}
