package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ModelProcDefAddDTO {

    private Long id;

    @NotNull(message = "建模流程名称不能为空")
    private String name;

    @NotNull(message = "建模工程ID不能为空")
    private Long modelProjectId;

    @NotNull(message = "建模画布内容不能为空")
    private String content;

    private String inferType;
}
