package com.ikas.ai.resourcecenter.module.template.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;

/**
 * @author li.hexian
 */
@TableName("t_template_group")
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class TemplateGroup {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    Long id;

    @NotNull
    @TableField("parent_id")
    Long parentId;

    @NotNull
    @TableField("name")
    String name;

    @NotNull
    @TableField("level")
    Integer level;

    @TableField("create_by")
    String createBy;

    @TableField("tenant_id")
    Long tenantId;
}
