package com.ikas.ai.server.module.flow.model;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.ikas.ai.handler.SetStringHandler;
import lombok.Data;

import java.util.Date;
import java.util.Set;

/**
 * @ClassName: ModelProcDefVersion
 * @description: 建模流程版本
 * @author: qi.yilai
 * @create: 2024-12-09 17:22
 */
@TableName("t_model_proc_def_version")
@Data
public class ModelProcDefVersion {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联的流程id
     */
    private Long modelProcDefId;

    private String content;

    private String inferType;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataSourceIds;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataViewIds;

    @TableField(value = "`type`")
    private Integer type;

    @TableField(value = "`version`")
    private Integer version;

    private String versionName;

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

    /**
     * 流处理与同步处理应用的结果字段信息：列名称、类型 json格式
     */
    @TableField("result_column_info")
    private String resultColumnInfo;

    /**
     * 流处理应用kafka输出组件配置信息
     */
    @TableField("kafka_output_node_config")
    private String kafkaOutputNodeConfig;

    @TableField(value = "`desc`")
    private String desc;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long tenantId;
}