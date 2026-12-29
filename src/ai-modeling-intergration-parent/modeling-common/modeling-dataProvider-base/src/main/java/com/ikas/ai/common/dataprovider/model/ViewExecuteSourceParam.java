package com.ikas.ai.common.dataprovider.model;

import com.ikas.ai.common.dataprovider.enums.SelectKeyword;
import com.ikas.ai.common.dataprovider.model.sql.*;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
public class ViewExecuteSourceParam {

    @NotNull(message = "数据集ID必填")
    private Long dataSetId;

    private List<SelectColumn> columns;

    private List<SelectKeyword> keywords;

    private Map<String, Set<String>> params;

    private List<FunctionColumn> functionColumns;

    private List<AggregateOperator> aggregators;

    private List<FilterOperator> filters;

    private List<GroupByOperator> groups;

    private List<OrderOperator> orders;

    private boolean concurrencyControl = true;

    private String concurrencyControlModel = "DIRTYREAD";

    private boolean cache = false;

    private int cacheExpires = 0;

    private boolean script = true;

    private PageInfo pageInfo;

    public boolean isEmpty() {
        return CollectionUtils.isEmpty(columns)
                && CollectionUtils.isEmpty(aggregators)
                && CollectionUtils.isEmpty(groups);
    }

}