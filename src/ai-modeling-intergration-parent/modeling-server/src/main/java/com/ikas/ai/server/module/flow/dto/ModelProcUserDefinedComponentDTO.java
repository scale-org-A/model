package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Description: 算法自定义组件DTO
 * @Author: qi.yilai
 * @Date: 2023/7/6 15:31
 * @Version: 1.0.0
 **/
@Data
public class ModelProcUserDefinedComponentDTO {

    /**
     * 工程id
     */
    @NotNull(message = "建模工程不能为空")
    private Long modelProjectId;

    /**
     * 流程id
     */
    @NotNull(message = "流程不能为空")
    private Long modelProcDefId;

    /**
     * 节点id
     */
    @NotNull(message = "建模工程不能为空")
    private Long modelProcNodeId;

    /**
     * 组件内容
     */
    @NotEmpty(message = "自定义组件内容不能为空")
    private String componentContent;

    /**
     * 组件名称
     */
    @NotEmpty(message = "自定义组件名称不能为空")
    private String name;

    private String desc;
}
