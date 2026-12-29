package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;


/**
 * @Description: 填值规则
 * @Author: dbh
 * @Date: 2023-11-07
 * @Version: V1.0
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_sys_fill_rule")
@EqualsAndHashCode(callSuper = false)
public class SysFillRule extends BaseEntity<Long,SysFillRule> {

    /**
     * 规则名称
     */
    @Excel(name = "规则名称", width = 15)
    private String ruleName;
    /**
     * 规则Code
     */
    @Excel(name = "规则Code", width = 15)
    private String ruleCode;
    /**
     * 规则实现类
     */
    @Excel(name = "规则实现类", width = 15)
    private String ruleClass;
    /**
     * 规则参数
     */
    @Excel(name = "规则参数", width = 15)
    private String ruleParams;
}
