package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/6 17:02
 * @version: V1.0
 */
@Getter
@Setter
public class ApiDataSourceAccessDTO {

    @NotNull(message = "数据源不能为空")
    private Long id;

    private Map<String, Object> params;

}
