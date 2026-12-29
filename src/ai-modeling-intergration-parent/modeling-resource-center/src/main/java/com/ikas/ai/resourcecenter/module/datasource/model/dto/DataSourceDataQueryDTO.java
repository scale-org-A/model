package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.InputStream;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/9/11 11:24
 * @version: V1.0
 */
@Getter
@Setter
public class DataSourceDataQueryDTO {

    @NotNull(message = "数据源ID不能为空")
    private Long id;

    private String table;

    @NotNull(message = "分页号码不能为空")
    private Long page;

    @NotNull(message = "分页长度不能为空")
    @Max(value = 5000, message = "分页长度不能大于5000")
    @Min(value = 1, message = "分页长度不能小于1")
    private Integer size;

    @JsonIgnore
    private InputStream is;
}
