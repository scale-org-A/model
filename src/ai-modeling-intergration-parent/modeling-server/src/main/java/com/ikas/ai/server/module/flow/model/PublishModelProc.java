package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.handler.SetStringHandler;
import lombok.Data;

import java.util.Date;
import java.util.Set;

/**
 * @Description: 流程发布
 * @Author: qi.yilai
 * @Date: 2022/11/1 15:03
 * @Version: 1.0.0
 **/
@TableName("t_publish_model_proc")
@Data
public class PublishModelProc {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long projectId;

    private String name;

    private Long modelProcDefId;

    /**
     * 流程类型 1= 批处理， 2=流处理, 3=同步处理
     */
    @TableField(value = "`type`")
    private Byte type;

    /**
     * 现在正在运行的流程实例
     */
    private Long currentProcInstanceId;

    /**
     * 节点
     */
    private String nodes;

    /**
     * 节点配置
     */
    private String configs;

    /**
     * 节点连线
     */
    @TableField(value = "`lines`")
    private String lines;

    /**
     * 画布内容
     */
    private String content;

    private Long userId;

    private Long tenantId;

    private String userName;

    private Date createTime;

    /**
     * 同步输入参数，json格式
     */
    private String syncInput;

    /**
     * 同步输出参数，json格式
     */
    private String syncOutput;

    /**
     * 流程参数，json格式
     */
    private String flowParam;

    /**
     * 发布最后一次节点执行相关信息
     */
    private String execInfo;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataSourceIds;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataViewIds;
}
