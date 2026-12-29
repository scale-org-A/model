package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @desc: 测点数据查询 DTO
 * @author: wx
 * @date: 2023/8/1 11:13
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointDataQueryDTO {

    /**
     * 测点ID
     */
    @NotNull(message = "测点不能为空")
    private Long id;

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 时间间隔
     */
    private Integer interval;

    /**
     * 采样量
     */
    private Integer samplingCount;

    /**
     * 颗粒度
     */
    private Float granularity;

    /**
     * 连接缓存key
     */
    private Long connCacheKey;

    /**
     * 偏移量
     */
    private long offset = 0L;

    private Long page;

    private Integer size;
}
