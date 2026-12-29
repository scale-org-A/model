package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.common.dataprovider.model.PageInfo;
import lombok.Data;

import javax.validation.constraints.NotNull;


/**
 * @author: wang.qining
 * @date: 2025/5/29 14:45
 */
@Data
public class PieChartSourceDTO {
    @NotNull(message = "数据集ID必填")
    private Long dataSetId;
    private String classifyColumn;
    private String statisticsColumn;
    /**
     * 百分比类别
     * 0：按总数计算百分比
     * 1：按总和计算百分比
     */
    private Integer percentType;
    private PageInfo pageInfo;
}
