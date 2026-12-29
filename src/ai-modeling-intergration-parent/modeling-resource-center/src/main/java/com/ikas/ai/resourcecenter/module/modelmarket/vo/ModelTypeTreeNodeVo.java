package com.ikas.ai.resourcecenter.module.modelmarket.vo;


import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.ModelTypeDTO;


public class ModelTypeTreeNodeVo extends ModelTypeDTO {

    /**
     * 模型节点
     */
    public static final Integer MODEL_NODE = 1;

    /**
     * 模型类型节点
     */
    public static final Integer MODEL_TYPE_NODE = 2;



    /**
     * 节点类型 1: 模型节点 2: 模型类型节点
     */
    private Integer nodeType;

    /**
     * 节点数量
     */
    private Integer childrenCount;

    public Integer getNodeType() {
        return nodeType;
    }

    public void setNodeType(Integer nodeType) {
        this.nodeType = nodeType;
    }

    public Integer getChildrenCount() {
        return childrenCount;
    }

    public void setChildrenCount(Integer childrenCount) {
        this.childrenCount = childrenCount;
    }
}
