package com.ikas.ai.resourcecenter.module.components.model.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 算法节点类型
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_model_proc_node_type")
@ApiModel(value = "内置组件")
public class SourceComponent implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键id")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @ApiModelProperty(value = "组件名称")
    @TableField("description")
    private String compName;

    @ApiModelProperty(value = "组件描述")
    @TableField("type_name")
    private String compDesc;

    @ApiModelProperty(value = "组件功能描述")
    @TableField("function_desc")
    private String compFuncDesc;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
