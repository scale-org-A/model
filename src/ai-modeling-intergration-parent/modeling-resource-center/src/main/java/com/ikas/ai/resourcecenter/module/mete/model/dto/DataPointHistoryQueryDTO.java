package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 11:13
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointHistoryQueryDTO {

    /**
     * 测点ID集合
     */
    @NotEmpty(message = "测点ID不能为空")
    private List<Long> ids;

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
     * 分页号码
     */
    @NotNull(message = "分页号码不能为空")
    private Integer page;

    /**
     * 分页长度
     */
    @NotNull(message = "分页长度不能为空")
    private Integer size;

}
