package com.ikas.ai.server.module.flow.listener;

/**
 * @Description: 流程日志
 * @Author: qi.yilai
 * @Date: 2022/8/23 19:01
 * @Version: 1.0.0
 **/
public class NodeLogConstant {

    public static final String START_LOG = "算法【%s】已启动";

    public static final String INVOKED_LOG = "算法【%s】已调用，返回状态码：%d";

    public static final String SUCCESS_LOG = "算法【%s】已执行成功，耗时：%s";

    public static final String SUCCESS_LOG_1 = "算法【%s】已执行成功，耗时：%s，已经完成第%d次循环";

    public static final String FAILURE_LOG = "算法【%s】执行失败：%s";

    public static final String FAILURE_LOG_1 = "算法【%s】执行失败：%s，，已经完成第%d次循环";

    public static final String WARNING_LOG = "， 告警信息：%s";
}
