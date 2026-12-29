package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @desc: 查询超级表标签（tags）
 * @author: wx
 * @date: 2024/4/15 14:40
 * @version: V1.0
 */
@Getter
@Setter
public class STableTagQueryDTO {

    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    @NotBlank(message = "超级表名称不能为空")
    private String stableName;

}
