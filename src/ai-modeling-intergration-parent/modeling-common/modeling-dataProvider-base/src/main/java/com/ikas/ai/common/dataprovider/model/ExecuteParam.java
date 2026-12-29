package com.ikas.ai.common.dataprovider.model;

import com.alibaba.fastjson.JSON;
import com.ikas.ai.common.dataprovider.enums.SelectKeyword;
import com.ikas.ai.common.dataprovider.model.sql.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExecuteParam implements Serializable {

    private List<SelectKeyword> keywords;

    private List<SelectColumn> columns;

    private List<AggregateOperator> aggregators;

    private List<FilterOperator> filters;

    private List<GroupByOperator> groups;

    private List<OrderOperator> orders;

    private List<FunctionColumn> functionColumns;

    private Set<SelectColumn> includeColumns;

    private PageInfo pageInfo;

    private boolean serverAggregate;

    private boolean concurrencyOptimize;

    private boolean cacheEnable;

    private int cacheExpires;

    @Override
    public String toString() {
        return JSON.toJSONString(JSON.toJSONString(this));
    }

    public static ExecuteParam empty() {
        ExecuteParam executeParam = new ExecuteParam();
        executeParam.setPageInfo(PageInfo.builder().pageNum(1).pageSize(Integer.MAX_VALUE).build());
        return executeParam;
    }

    public static boolean isEmpty(ExecuteParam executeParam){
        return executeParam == null || (CollectionUtils.isEmpty(executeParam.getAggregators()) &&
                CollectionUtils.isEmpty(executeParam.getColumns()) &&
                CollectionUtils.isEmpty(executeParam.getFunctionColumns()) &&
                CollectionUtils.isEmpty(executeParam.getFilters()) &&
                CollectionUtils.isEmpty(executeParam.getGroups()) &&
                CollectionUtils.isEmpty(executeParam.getKeywords()) &&
                CollectionUtils.isEmpty(executeParam.getOrders()));
    }

}