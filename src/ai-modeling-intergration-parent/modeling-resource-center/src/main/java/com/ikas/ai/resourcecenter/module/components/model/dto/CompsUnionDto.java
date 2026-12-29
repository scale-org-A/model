package com.ikas.ai.resourcecenter.module.components.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
@ApiModel(value = "组件库联合Dto")
public class CompsUnionDto implements Serializable {

    @ApiModelProperty(value = "组件名称")
    private String compName;

    @ApiModelProperty(value = "组件描述")
    private String compDesc;

    @ApiModelProperty(value = "组件状态 0=待审核，1=审核通过，2=审核不通过")
    private Integer compStatus;

    @ApiModelProperty(value = "组件类型 0：内置，1：自定义")
    private Integer compType;

    private Long classifyId;
}
