package com.ikas.ai.resourcecenter.module.mete.model.dto;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @desc: 测点导出 DTO
 * @author: wx
 * @date: 2024/4/19 10:48
 * @version: V1.0
 */
public class MeteDownloadDTO {

    /**
     * 厂站ID
     */
    @NotNull(message = "厂站ID不能为空")
    private Long plantStationId;

    /**
     * 所选测点ID
     */
    private List<Long> meteIds;

}
