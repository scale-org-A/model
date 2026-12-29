package com.ikas.ai.resourcecenter.module.components.model.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author: wang.qining
 * @date: 2023/10/16 15:20
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_model_formula_function")
@ApiModel(value = "公式函数")
public class FormulaFunction implements Serializable {

    @ApiModelProperty(value = "主键id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "函数名称")
    @TableField("function_name")
    private String functionName;

    @ApiModelProperty(value = "函数中文名称")
    @TableField("cn_function_name")
    private String cnFunctionName;

    @ApiModelProperty(value = "函数类型")
    @TableField("function_type")
    private String functionType;

    @ApiModelProperty(value = "返回类型")
    @TableField("return_type")
    private String returnType;

    @ApiModelProperty(value = "参数")
    @TableField("parameter")
    private String parameter;

    @ApiModelProperty(value = "函数说明")
    @TableField("description")
    private String description;

    @ApiModelProperty(value = "使用状态：启动1，禁用0")
    @TableField("use_state")
    private Integer useState;
}
