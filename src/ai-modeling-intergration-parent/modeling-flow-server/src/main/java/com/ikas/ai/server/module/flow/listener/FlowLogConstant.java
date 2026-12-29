package com.ikas.ai.server.module.flow.listener;

/**
 * @Description: 流程日志
 * @Author: qi.yilai
 * @Date: 2022/8/23 19:01
 * @Version: 1.0.0
 **/
public class FlowLogConstant {

    public static final String START_LOG = "【%s】启动";

    public static final String STOP_LOG = "【%s】已停止";

    public static final String PAUSE_LOG = "【%s】已暂停";

    public static final String SUCCESS_LOG = "【%s】执行完毕，总耗时：%s";

    public static final String SUCCESS_LOG_1 = "【%s】执行完毕，总耗时：%s，已完成第%d次循环";

    public static final String FAILURE_LOG = "【%s】执行失败，%s，总耗时：%s";

    public static final String FAILURE_LOG_1 = "【%s】执行失败，%s，总耗时：%s，已完成第%d次循环";
}
