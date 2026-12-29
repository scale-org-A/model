package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.enums.TableTypeEnum;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

/**
 * @desc: 表信息查询 DTO
 * @author: wx
 * @date: 2024/4/12 16:52
 * @version: V1.0
 */
@Getter
@Setter
public class TableQueryDTO  {

    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    private TableTypeEnum type;

    private String key;

    private Integer page = 1;

    private Integer size = 100;

}
