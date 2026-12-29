package com.ikas.ai.auth.model.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

import java.io.Serializable;

@Data
public class DataRuleQueryDTO implements Serializable {

    /**
     * 关联菜单
     */
    @NotBlank(message = "菜单id必填")
    private String menuId;
    /**
     * 规则名称
     */
    private String ruleName;
    /**
     * 规则字段
     */
    private String ruleColumn;
    /**
     * 条件规则
     */
    private String ruleConditions;
    /**
     * 规则值
     */
    private String ruleValue;
    /**
     * 规则状态 0无效 1有效
     */
    private Integer status;
    /**
     * 备注信息
     */
    private String description;

}
