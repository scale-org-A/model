package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.*;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;


/**
 * @version V1.0
 * @title: 操作日志实体
 * @description: 操作日志实体 * @date: 2018-09-30 15:53:25
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_operate_log")
@AllArgsConstructor
@NoArgsConstructor
public class OperationLog extends BaseEntity<Long,OperationLog> {

    /**
     * 成功
     */
    public final static String OPERATION_LOG_SUCCESS = "1";
    /**
     * 失败
     */
    public final static String OPERATION_LOG_FAIL = "0";


    /**
     * 功能模块
     */
    @TableField(value = "title")
    private String title;
    /**
     * 功能点
     */
    @TableField(value = "function_name")
    private String function;
    /**
     * 日志内容
     */
    @TableField(value = "content")
    private String content;
    /**
     * 操作方式
     */
    @TableField(value = "log_type")
    private String logType;
    /**
     * 请求URI
     */
    @TableField(value = "request_uri")
    private String requestUri;
    /**
     * 浏览器
     */
    @TableField(value = "browser")
    private String browser;
    /**
     * 操作系统
     */
    @TableField(value = "os")
    private String os;
    /**
     * 请求URI
     */
    @TableField(value = "operation_ip")
    private String operationIp;
    @TableField(value = "operation_name")
    private String operationName;
    @TableField(value = "operation_username")
    private String operationUsername;
    /**
     * 操作方法
     */
    @TableField(value = "method")
    private String method;
    /**
     * 数据
     */
    @TableField(value = "params")
    private String params;
    /**
     * 异常信息
     */
    @TableField(value = "msg")
    private String msg;
    /**
     * 请求状态
     */
    @TableField(value = "status")
    private String status;
    /**
     * 请求操作
     */
    @TableField(value = "request_action")
    private String requestAction;

}
