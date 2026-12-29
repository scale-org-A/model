package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

/**
 * 模型应用
 *
 * @author lv.yi
 */
@TableName(value = "t_model_app_monitor_rule", autoResultMap = true)
@Data
public class ModelAppMonitorRule extends BaseEntity<Long, ModelAppMonitorRule> implements Serializable {

    /**
     * 规则编码
     */
    private String ruleNo;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 阈值规则说明
     */
    private String ruleDesc;

    /**
     * 关联对象
     */
    private String bindType;

    /**
     * 关联租户id
     */
    private Long bindTenantId;

    /**
     * 关联参数名称
     */
    private String bindParamName;

    /**
     * 是否启用 0未启用 1启用
     */
    private Integer status;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}