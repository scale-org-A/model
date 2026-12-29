package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2024/8/21 9:57
 */
@Data
public class IntervalDataQueryDTO {
    /**
     * 测点id，多个id以,分割
     */
    @NotNull(message = "测点ID不能为空")
    private String meteIds;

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
}
