package com.ikas.ai.resourcecenter.module.modelmarket.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;


/**
 * 模型类型，多级，树形结构
 */
@TableName(value = "t_model_type")
@Data
@SuperBuilder
@AllArgsConstructor
public class ModelType extends BaseEntity<Long, ModelType> {

    // 设备类型名称
    @TableField("`name`")
    private String name;

    // 设备类型父级ID
    private Long parentId;

    // 设备类型父级ID
    @TableField(exist = false)
    private String parentName;

    // 是否可用
    private boolean enabled;

    // 排列顺序
    @TableField("`order`")
    private int order;

    // 子类型
    @TableField(exist = false)
    private List<ModelType> children = new ArrayList<>();

    @TableField(exist = false)
    private Integer isLeaf;

    public ModelType() {

    }

    public ModelType(Long id, String name, Long parentId) {
        this.id = id;
        this.name = name;
        this.parentId = parentId;
        this.enabled = true;
    }

    public ModelType(Long id, String name, Long parentId, boolean enabled) {
        this(id, name, parentId);
        this.enabled = enabled;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public List<ModelType> getChildren() {
        return children;
    }

    public void setChildren(List<ModelType> children) {
        this.children = children;
    }

    public Integer getIsLeaf() {
        return isLeaf;
    }

    public void setIsLeaf(Integer isLeaf) {
        this.isLeaf = isLeaf;
    }
}
