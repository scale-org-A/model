package com.ikas.ai.auth.model;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

/**
 * @version V1.0
 * @title: 登陆日志实体
 * @description: 登陆日志实体
 */
@Data
@TableName("t_sys_login_log")
public class LoginLog extends Model<LoginLog> {

    /**
     * 访问ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 登录账号
     */
    @Excel(name = "登录账号", orderNum = "0", width = 15)
    @TableField(value = "login_name")
    private String loginName;
    /**
     * 登录IP地址
     */
    @TableField(value = "login_ip")
    @Excel(name = "登录IP", orderNum = "1", width = 20)
    private String loginIp;
    /**
     * 登录地点
     */
    @Excel(name = "登录地点", orderNum = "2")
    @TableField(value = "login_location")
    private String loginLocation;
    /**
     * 浏览器类型
     */
    @Excel(name = "浏览器类型", orderNum = "3")
    @TableField(value = "browser")
    private String browser;
    /**
     * 操作系统
     */
    @Excel(name = "操作系统", orderNum = "4", width = 15)
    @TableField(value = "os")
    private String os;
    /**
     * 登录状态（1成功 -1失败）
     */
    @Excel(name = "登录状态", replace = {"成功_1", "失败_-1", "退出_0"}, orderNum = "5")
    @TableField(value = "status")
    private String status;
    /**
     * 提示消息
     */
    @Excel(name = "提示消息", orderNum = "6", width = 20)
    @TableField(value = "msg")
    private String msg;

    /**
     * 参数信息
     */
    @TableField(value = "param")
    private String param;

    /**
     * 访问时间
     */
    @Excel(name = "操作时间", orderNum = "7", format = "yyyy-MM-dd HH:mm:ss", width = 30)
    @TableField(value = "login_time")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

    /**
     * 租户id
     */
    private Long tenantId;


}
