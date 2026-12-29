package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @Description: 用户自定义组件
 * @Author: qi.yilai
 * @Date: 2023/7/6 14:58
 * @Version: 1.0.0
 **/
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_model_proc_userdefined_component")
public class ModelProcUserDefinedComponent extends BaseEntity<Long, ModelProcUserDefinedComponent> {

    private Long modelProjectId;

    private Long modelProcDefId;

    private Long modelProcNodeTypeId;

    private String modelProcNodeTypeName;

    /**
     * 自定义组件内容
     */
    private String componentContent;

    private String name;

    private String description;

    @TableField(exist = false)
    private String compFuncDesc;

    @TableField(exist = false)
    private Integer status;

    @TableField(exist = false)
    private Byte type;
}
