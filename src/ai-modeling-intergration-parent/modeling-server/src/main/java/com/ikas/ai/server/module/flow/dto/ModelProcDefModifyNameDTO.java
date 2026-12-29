package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ModelProcDefModifyNameDTO {

    private Long id;

    @NotNull(message = "建模流程名称不能为空")
    private String name;
}
