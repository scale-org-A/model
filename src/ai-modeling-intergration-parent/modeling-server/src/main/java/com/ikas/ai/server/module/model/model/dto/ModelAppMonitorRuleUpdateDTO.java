package com.ikas.ai.server.module.model.model.dto;

import com.ikas.ai.server.module.model.enums.BindParamEnum;
import com.ikas.ai.server.module.model.enums.BindTypeEnum;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ModelAppMonitorRuleUpdateDTO {

    @NotNull(message = "id不能为空")
    private Long id;

    /**
     * 规则编码
     */
    @NotNull(message = "规则编码不能为空")
    private String ruleNo;

    /**
     * 规则名称
     */
    @NotNull(message = "规则名称不能为空")
    private String ruleName;

    /**
     * 阈值规则说明
     */
    private String ruleDesc;

    /**
     * 关联对象
     */
    private BindTypeEnum bindType;

    /**
     * 关联参数名称
     */
    private BindParamEnum bindParamName;
}
