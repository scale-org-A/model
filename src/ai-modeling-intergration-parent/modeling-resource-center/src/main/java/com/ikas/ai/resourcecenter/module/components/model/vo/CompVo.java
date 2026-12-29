package com.ikas.ai.resourcecenter.module.components.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * <p>
 * 自定义算法组件
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Data
@ApiModel(value = "组件Vo")
public class CompVo {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("组件名称")
    private String compName;

    @ApiModelProperty("组件内容")
    private String compContent;

    @ApiModelProperty("组件描述")
    private String compDesc;

    @ApiModelProperty(value = "组件功能描述")
    private String compFuncDesc;

    @ApiModelProperty("组件审核状态：0=未审核 ， 1=已经审核， 2=审核不通过")
    private Integer compStatus;

    @ApiModelProperty("审核意见")
    private String auditOpinion;

    @ApiModelProperty(value = "组件类型 0：内置，1：自定义")
    private Integer compType;

    @ApiModelProperty("组件来源 1=工程内共享，2=已分享资源中心，3=外部导入")
    private Integer compComeFrom;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8",shape=JsonFormat.Shape.STRING)
    private Date createTime;

    @ApiModelProperty(value = "创建人")
    private String createBy;

    @ApiModelProperty(value = "模型是否来自授权，0：否，1：是")
    private Integer isAuthorize = 0;

    @ApiModelProperty(value = "授权范围")
    private String authScope;

}
