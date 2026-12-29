package com.ikas.ai.resourcecenter.module.components.model.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.ikas.ai.node.INode;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wuyf
 * @date 2023/7/7 17:29
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "组件库联合返回树型Vo")
public class CompsUnionTreeVo extends CompsUnionVo implements INode<CompsUnionTreeVo> {


    /**
     * 父节点ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;

    /**
     * 子孙节点
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CompsUnionTreeVo> children;

    /**
     * 是否有子孙节点
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Boolean hasChildren;

    /**
     * 组件类型：0内置组件,1自定义组件
     */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Integer compType;

    @Override
    public Long getParentId() {
        return this.parentId;
    }

    @Override
    public List<CompsUnionTreeVo> getChildren() {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        return this.children;
    }
}
