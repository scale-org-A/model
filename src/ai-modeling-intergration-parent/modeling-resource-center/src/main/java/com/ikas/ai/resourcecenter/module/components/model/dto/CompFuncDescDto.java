package com.ikas.ai.resourcecenter.module.components.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 算法节点类型
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Data
@ApiModel(value = "组件描述修改Dto")
public class CompFuncDescDto implements Serializable {

    @ApiModelProperty(value = "主键id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "组件类型 0：内置，1：自定义")
    @NotNull(message = "组件类型不能为空")
    private Integer compType;

    @ApiModelProperty(value = "组件名称")
    private String compName;

    @ApiModelProperty(value = "组件功能描述")
    private String compFuncDesc;
}
