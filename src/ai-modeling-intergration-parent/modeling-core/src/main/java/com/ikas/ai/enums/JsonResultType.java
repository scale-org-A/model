package com.ikas.ai.enums;

/**
 * json返回对象类型
 * @author dbh
 */
public enum JsonResultType {

    // 请求成功
    OK(200),

    // 重定向
    REDIRECTREQUEST(301),

    // 路径请求错误
    BADREQUEST(400),

    // 无权限访问 认证失败
    UNAUTHORIZED(401),

    //拒绝访问
    FORBIDDEN(403),

    // 路径请求错误
    NOTFOUND(404),

    // 请求超时
    REQUESTTIMEOUT(408),

    // 系统错误
    INTERNALSERVERERROR(500),

    // token失效
    NETWORK_AUTHENTICATION_REQUIRED(511),

    // 错误
    ERROR(1000),

    // 参数校验错误
    INVALIDPARAM(1001),

    // 处理超时
    TIMEOUT(1002),

    // REFRESH_TOKEN
    REFRESH_TOKEN(1003),

    // SESSION过期
    SESSIONTIMEOUT(1003),

    // 访问失败
    ACCESSFAILURE(1004),

    // 没有登录
    NOLOGIN(1005),

    // 锁定
    LOCK(1006),

    //任务终止
    TERMINATED(1007);

    private int value;

    /**
     * 获取枚举值
     *
     * @return
     */
    public int getValue() {
        return value;
    }

    /**
     * 构造函数
     *
     * @param value
     */
    JsonResultType(int value) {
        this.value = value;
    }
}
