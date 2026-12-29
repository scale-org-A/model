package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/14 11:09
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataSourceTreeVO {
    @ApiModelProperty(name = "数据库数据源")
    private List<JSONObject> jdbcDataSource;

    @ApiModelProperty(name = "API数据源")
    private List<JSONObject> apiDataSource;

    @ApiModelProperty(name = "测点数据表")
    private List<JSONObject> meteTables;
}
