package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 11:13
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointOutQueryDTO {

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
     * 越界数量
     */
    @NotNull(message = "越界数量不能为空")
    private Integer outCount;

    /**
     * 分页大小
     */
    private int size = 100;

    /**
     * 页码：从1开始
     */
    private int page = 1;

}
