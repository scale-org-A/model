package com.ikas.ai.resourcecenter.module.components.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author wuyf
 * @date 2023/7/7 17:29
 */
@Data
@Accessors(chain = true)
@ApiModel(value = "组件库联合返回Vo")
public class CompsUnionVo {

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "组件名称")
    private String compName;

    @ApiModelProperty(value = "组件描述")
    private String compDesc;

    @ApiModelProperty(value = "组件功能描述")
    private String compFuncDesc;

    @ApiModelProperty(value = "组件状态 0=待审核，1=审核通过，2=审核不通过")
    private Integer compStatus;

    @ApiModelProperty(value = "组件状态描述 0=待审核，1=审核通过，2=审核不通过")
    private String compStatusDesc;

    @ApiModelProperty(value = "组件类型，0：内置，1：自定义")
    private Integer compType;

    @ApiModelProperty(value = "组件类型描述，0：内置，1：自定义")
    private String compTypeDesc;

    @ApiModelProperty(value = "模型是否来自授权，0：否，1：是")
    private Integer isAuthorize = 0;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8",shape=JsonFormat.Shape.STRING)
    private Date createTime;
}
