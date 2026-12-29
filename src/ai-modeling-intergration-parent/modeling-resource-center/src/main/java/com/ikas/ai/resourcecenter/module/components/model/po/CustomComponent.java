package com.ikas.ai.resourcecenter.module.components.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 自定义算法组件
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_model_proc_share_component")
public class CustomComponent extends BaseEntity<Long, CustomComponent> {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("组件内容")
    @TableField("component_content")
    private String compContent;

    @ApiModelProperty("自定义组件名称")
    @TableField("name")
    private String compName;

    @ApiModelProperty("组件审核状态：0=未审核 ， 1=已经审核， 2=审核不通过")
    @TableField("status")
    private Integer compStatus;

    @ApiModelProperty("审核意见")
    @TableField("audit_opinion")
    private String auditOpinion;

    @ApiModelProperty("组件描述")
    @TableField("description")
    private String compDesc;

    @ApiModelProperty("组件功能描述")
    @TableField("function_desc")
    private String compFuncDesc;

    @ApiModelProperty("组件来源 1=已分享资源中心，2=外部导入")
    @TableField("type")
    private Integer compComeFrom;

}
