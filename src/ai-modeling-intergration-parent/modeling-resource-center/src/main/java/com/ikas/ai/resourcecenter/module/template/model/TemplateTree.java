package com.ikas.ai.resourcecenter.module.template.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author li.hexian
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TemplateTree extends TemplateGroup {

    /**
     * 模型节点
     */
    public static final Integer TEMPLATE_TYPE = 1;

    /**
     * 模型类型节点
     */
    public static final Integer TEMPLATE_TYPE_GROUP = 2;

    Integer nodeType;
    List<TemplateTree> children;
    Integer childrenCount;

}
