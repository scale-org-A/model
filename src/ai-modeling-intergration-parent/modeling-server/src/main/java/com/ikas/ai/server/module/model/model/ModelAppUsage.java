package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 模型应用使用记录
 *
 * @author lv.yi
 */
@TableName(value = "t_model_app_usage")
@Data
public class ModelAppUsage implements Serializable {
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 调用方名称
     */
    private Long userId;

    /**
     * 调用方名称
     */
    @TableField(exist = false)
    private String username;

    /**
     * 使用的token
     */
    private String token;

    /**
     * IP
     */
    private String ip;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 耗时
     */
    private Long runTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 成功
     */
    private Integer success;

    /**
     * 流程id
     */
    private Long flowId;

    /**
     * appid
     */
    private Long appId;

    /**
     * 实例id
     */
    private Long instanceId;

    /**
     * tenantId
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 实例id
     */
    @TableField(exist = false)
    private Long total;

    /**
     * 实例id
     */
    @TableField(exist = false)
    private Long successCount;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}