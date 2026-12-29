package com.ikas.ai.resourcecenter.module.template.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@TableName("t_template_relation")
public class TemplateGroupRelation extends BaseEntity<Long,TemplateGroupRelation> {
    @TableField("template_id")
    Long templateId;
    @TableField("template_group_id")
    Long templateGroupId;
}
