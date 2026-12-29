package com.ikas.ai.resourcecenter.module.datasource.model.dto;


import com.ikas.ai.common.model.base.PageInfo;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.dataprovider.enums.ScriptTypeEnum;
import com.ikas.dataprovider.model.JoinColumn;
import com.ikas.dataprovider.model.ScriptVariable;
import com.ikas.dataprovider.model.SelectColumn;
import com.ikas.dataprovider.model.sqloperator.FilterOperator;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class TestExecuteParamDTO extends PageInfo {

    /**
     * presto数据源查询时需要指定catalog
     */
    private String catalogName;
    /**
     * 数据库名称
     */
    private String databaseName;

    /**
     * 表名称
     */
    private String tableName;

    /**
     * 数据集id
     */
    private String sourceId;

    /**
     * 执行sql
     */
    private String script;

    /**
     * 列集合
     */
    private List<SelectColumn> columns;

    /**
     * 查询条件
     */
    private List<FilterOperator> filters;

    private List<JoinColumn> joinColumns;

    /**
     * 查询类型
     */
    @NotNull
    private ScriptTypeEnum scriptTypeEnum;

    /**
     * 变量集合
     */
    private List<ScriptVariable> variables;

    /**
     * 每页显示条数
     */
    private Integer pageSize = 2000;

    /**
     * 新增临时存储数据源信息
     */
    private DataSource dataSource;

    /**
     * 查询数据总量
     */
    private Integer dataTotal;

    private boolean test;

}