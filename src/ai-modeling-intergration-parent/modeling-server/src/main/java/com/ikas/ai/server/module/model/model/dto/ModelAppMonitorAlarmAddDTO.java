package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ModelAppMonitorAlarmAddDTO {
    /**
     * 告警时间
     */
    private Date alarmTime;

    /**
     * 告警级别
     */
    private Integer alarmLevel;

    /**
     * 告警名称
     */
    private String alarmName;

    /**
     * 是否发布1已发布0未发布
     */
    private Integer publishStatus;

    /**
     * 应用类型1批处理 2流处理 3同步处理
     */
    private Integer appType;

    /**
     * 工程id
     */
    private Long projectId;

    /**
     * 流程id
     */
    private Long flowId;
}
