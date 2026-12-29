package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc: 测点导出 DTO
 * @author: wx
 * @date: 2023/8/1 11:13
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointDataExportDTO {

    /**
     * 测点ID集合
     */
    @NotEmpty(message = "测点ID不能为空")
    private List<Long> ids;

    /**
     * 开始时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

}
