package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author: xu.yi
 * @create time: 2023/8/2
 * @Description: TODO
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_model_proc_share_component")
public class ModelProcShareComponent extends BaseEntity<Long, ModelProcShareComponent> {
    /**
     * 共享组件内容
     */
    private String componentContent;

    private String name;

    private Integer status;

    private String auditOpinion;

    private Byte type;

    private String description;

}
