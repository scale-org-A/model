package com.ikas.ai.resourcecenter.module.template.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

/**
 * @author li.hexian
 */
@TableName("t_template_node")
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TemplateNode {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    Long id;
    @TableField("order_id")
    Integer orderId;
    @TableField("description")
    String description;
    @TableField("function_desc")
    String functionDesc;
    @TableField("type_name")
    String typeName;
    @TableField("template_id")
    Long templateId;
}
