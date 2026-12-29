package com.ikas.ai.resourcecenter.module.modelmarket.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 模型和模型类型关系表
 * </p>
 *
 * @author chenjunhong
 * @since 2023-07-11
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("t_model_type_relation")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModelTypeRelation {


    @TableId(value = "id", type = IdType.ASSIGN_ID)
    protected Long id;

    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 模型类型id
     */
    private Long modelTypeId;

    /**
     * 父模型类型id
     */
    private Long parentModelTypeId;

    //创建人
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    private String createBy;
    //创建时间
    private Date createTime;
    //修改人
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    private String updateBy;
    //修改时间
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
    //租户ID
    @TableField(value = "tenant_id", fill = FieldFill.INSERT_UPDATE)
    private Long tenantId;
}
