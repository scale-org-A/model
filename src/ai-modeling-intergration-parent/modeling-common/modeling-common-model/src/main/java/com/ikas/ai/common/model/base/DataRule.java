package com.ikas.ai.common.model.base;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@SuperBuilder
@Accessors(chain = true)
@TableName(value = "t_sys_menu_data_rule")
public class DataRule extends BaseEntity<String,DataRule> {

    /**
     * 关联菜单
     */
    @NotBlank(message = "菜单id必填")
    @TableField(value = "menu_id")
    private String menuId;
    /**
     * 规则名称
     */
    @NotBlank(message = "规则名称必填")
    @TableField(value = "rule_name")
    private String ruleName;
    /**
     * 规则字段
     */
    @NotBlank(message = "规则字段必填")
    @TableField(value = "rule_column")
    private String ruleColumn;
    /**
     * 条件规则
     */
    @NotBlank(message = "规则条件必填")
    @TableField(value = "rule_conditions")
    //@BindField(entity = SysDictItem.class,field = "itemText",conditions = @JoinCondition(selfField = "ruleConditions", joinField = "itemValue"), customCondition = " dict_id = (select id from t_sys_dict where code='datarule')")
    private String ruleConditions;
    /**
     * 规则值
     */
    @NotBlank(message = "规则值必填")
    @TableField(value = "rule_value")
    private String ruleValue;
    /**
     * 规则状态 0无效 1有效
     */
    @NotNull(message = "状态必填")
    private Integer status = 1;

    /**
     *  备注信息
     */
    private String description;

}
