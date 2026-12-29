package com.ikas.ai.resourcecenter.module.template.model.dto;

import lombok.Data;

/**
 * 模板移动的dto
 */
@Data
public class TemplateUpdateDto {
    /**
     * 文件夹或模板的ID
     */
    private Long id;
    /**
     * 文件夹或模板的父级ID
     */
    private Long parentId;
    private Integer nodeType;
}
