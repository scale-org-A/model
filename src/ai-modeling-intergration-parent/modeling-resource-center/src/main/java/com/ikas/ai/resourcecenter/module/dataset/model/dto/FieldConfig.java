package com.ikas.ai.resourcecenter.module.dataset.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @desc: 字段设置
 * @author: tanrenchao
 * @date: 2023/7/6 15:33
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FieldConfig {
    @ApiModelProperty(name = "所属数据源id")
    private String dataSource;
    @ApiModelProperty(name = "所属数据库名")
    private String database;
    @ApiModelProperty(name = "所属表名")
    private String table;
    @ApiModelProperty(name = "字段名")
    private String field;
    @ApiModelProperty(name = "别名")
    private String alias;
    @ApiModelProperty(name = "处理规则操作符")
    private String operator;
    @ApiModelProperty(name = "处理规则值")
    private Object value;
    @ApiModelProperty(name = "字段类型")
    private String valueType;
}
