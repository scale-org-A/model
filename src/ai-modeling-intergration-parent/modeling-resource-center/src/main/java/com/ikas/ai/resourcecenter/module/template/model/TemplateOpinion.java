package com.ikas.ai.resourcecenter.module.template.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

@Data
@TableName("t_template_opinion")
public class TemplateOpinion extends BaseEntity<Long,TemplateOpinion>{
    @TableField("status")
    Integer status;
    @TableField("opinion")
    String opinion;
    @TableField("version")
    Integer version;
    @TableField("template_id")
    Long templateId;
}
