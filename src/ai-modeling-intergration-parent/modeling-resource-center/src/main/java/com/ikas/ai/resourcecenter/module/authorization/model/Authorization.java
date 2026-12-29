package com.ikas.ai.resourcecenter.module.authorization.model;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;


/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表实体类
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "t_object_authorization")
public class Authorization extends BaseEntity<Long,Authorization> {
    
    //授权类型: datasource, model, component, dataset, template
    private String type;
    //对象主键id (包括datasource, model, component)
    @TableField(value = "object_id")
    private Long objectId;
    //是否为公共授权
    @TableField(value = "is_public")
    private Boolean isPublic;

}

