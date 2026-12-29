package com.ikas.ai.resourcecenter.module.components.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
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
@ApiModel(value = "组件审核Dto")
public class CompsReviewDto implements Serializable {

    @ApiModelProperty(value = "主键id")
    @NotNull(message = "id不能为空")
    private Long id;

    @ApiModelProperty(value = "审核结果 1：审核通过， 2-审核不通过", required = true)
    @NotNull(message = "审核结果不能为空")
    @Pattern(regexp = "[12]", message = "审核结果的值不在范围内【1，2】")
    private String reviewStatus;

    @ApiModelProperty(value = "审核意见")
    @Length(max = 200, message = "审核意见内容不能超过200字符")
    private String auditOpinion;
}
