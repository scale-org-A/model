package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;

import lombok.Data;

import java.util.List;


/**
 * 模型类型，多级，树形结构
 */
@Data
public class ModelTypeDTO {

    protected Long id;

    // 模型类型名称
    private String name;


    // 新类型名称
    private String newName;

    // 模型类型父级ID
    private Long parentId;

    /**
     * 模型id
     */
    private Long modelId;

    protected Long tenantId;

    // 模型类型父级ID
    private String parentName;

    // 是否可用
    private boolean enabled;

    // 排列顺序
    private int order;

    // 子模型
//    @JSONField(serialzeFeatures = {SerializerFeature.DisableCircularReferenceDetect})
    private List<ModelTypeDTO> children;

    private Integer isLeaf;

}
