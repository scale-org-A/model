package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;

@TableName(value = "t_model_app_monitor_rule_config", autoResultMap = true)
@Data
public class ModelAppMonitorRuleConfig extends BaseEntity<Long, ModelAppMonitorRuleConfig> implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long ruleId;

    private String comparisonSymbol;

    private Integer value;

    private String logicalSymbol;

    private String ruleLevel;
}
