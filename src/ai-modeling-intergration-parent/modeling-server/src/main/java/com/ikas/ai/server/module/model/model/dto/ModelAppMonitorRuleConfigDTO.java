package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class ModelAppMonitorRuleConfigDTO {

    private Long ruleId;

    /**
     * 告警规则
     */
    private List<ConfigRuleDTO> ruleConfigs;

}
