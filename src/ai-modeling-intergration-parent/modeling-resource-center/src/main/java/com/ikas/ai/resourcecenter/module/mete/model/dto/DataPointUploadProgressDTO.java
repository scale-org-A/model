package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @desc: 更新进度DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointUploadProgressDTO {

    /**
     * 记录ID
     */
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 进度值
     */
    @NotNull(message = "进度值不能为空")
    @Min(value = 1, message = "进度值必须大于0")
    private Long progress;

}
