package com.ikas.ai.resourcecenter.module.components.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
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
@ApiModel(value = "组件导入Dto")
public class CompsImportDto implements Serializable {

    @ApiModelProperty(value = "组件名称")
    @NotBlank(message = "组件名称不能为空")
    @Length(max = 30, message = "组件名称最长不能超过30字符")
    private String compName;

    @ApiModelProperty(value = "组件描述")
    @Length(max = 200, message = "组件描述最长不能超过200字符")
    private String compDesc;
}
