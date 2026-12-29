package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @ClassName: ModelProcDefVersionDTO
 * @description: 流程版本DTO
 * @author: qi.yilai
 * @create: 2024-12-10 14:47
 */
@Data
public class ModelProcDefVersionDTO {

    /**
     * 流程id
     */
    @NotNull(message = "流程id不能为空")
    private Long modelProcDefId;

    @NotNull(message = "版本不能为空")
    private Integer version;

    @NotNull(message = "版本名称不能为空")
    private String versionName;

    private String desc;
}