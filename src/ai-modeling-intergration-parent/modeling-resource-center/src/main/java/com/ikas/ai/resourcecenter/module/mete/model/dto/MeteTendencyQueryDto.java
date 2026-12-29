package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2023/6/28 14:14
 */
@Data
public class MeteTendencyQueryDto {
    /**
     * 测点表主键，用于查询单个测点的数据
     */
    private Long meteId;
    /**
     * 测点id，多个id以,分割
     */
    private String meteIdList;
    /**
     * 组id
     */
    private Long tendencyGroupId;
    /**
     * 开始时间
     */
    private String startTime;
    /**
     * 结束时间
     */
    private String endTime;
    /**
     * 数据间隔
     */
    private String interval;
    /**
     * 颗粒度百分比
     */
    private String granularity;
    /**
     * 是否为历史数据
     */
    private Integer isHistoryData;
    /**
     * 数据集名称
     */
    private String dataSetName;
    /**
     * 数据集描述
     */
    private String dataSetDescription;
}
