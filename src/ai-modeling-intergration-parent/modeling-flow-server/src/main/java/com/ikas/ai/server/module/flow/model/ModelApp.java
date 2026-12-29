package com.ikas.ai.server.module.flow.model;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 模型应用
 *
 * @author lv.yi
 */
@TableName(value = "t_model_app", autoResultMap = true)
@Data
public class ModelApp implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 主键
     */
    @TableField(exist = false)
    private List<Long> ids;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    @TableField("`desc`")
    private String desc;

    /**
     * 应用类型
     */
    private Integer type;

    /**
     * 工程id
     */
    private Long projectId;

    /**
     * 工程名
     */
    @TableField(exist = false)
    private String projectName;

    /**
     * 流程id
     */
    private Long flowId;

    /**
     * 工程名
     */
    @TableField(exist = false)
    private String flowName;

    /**
     * 版本id
     */
    private Long versionId;

    /**
     * 运行状态 1: 未运行 2: 运行中 3: 运行成功 4: 运行失败
     */
    private Integer status;

    /**
     * 是否启用
     */
    private Integer enabled;

    /**
     * 创建人id
     */
    private Long creator;

    /**
     * 创建人名称
     */
    @TableField(exist = false)
    private String creatorName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 上次运行时间
     */
    private Date lastRunTime;

    /**
     * 是否定时
     */
    private Integer isTimer;

    /**
     * 能否定时
     */
    private Integer canTimer;

    /**
     * 流程信息
     */
    @TableField(exist = false)
    private String flow;

    /**
     * UUID - appId
     */
    private String appId;

    /**
     * 定时信息
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject timer;

    /**
     * 允许api调用
     */
    private Integer hasApi;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}