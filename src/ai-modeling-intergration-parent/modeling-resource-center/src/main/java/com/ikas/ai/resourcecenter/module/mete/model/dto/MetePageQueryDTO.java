package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2023/6/27 16:04
 */
@Data
public class MetePageQueryDTO implements Serializable {

    /**
     * 厂站ID
     */
    @NotNull(message = "厂站ID必填")
    private Long plantStationId;

    /**
     * 模糊匹配字段
     */
    private String fuzzyMatch;

    /**
     * 机组ID
     */
    private List<Long> plantStationUnitIds;
    /**
     * 通用点名ID
     */
    private List<Long> plantStationPointIds;
    /**
     * 测点类型
     */
    private List<String> meteTypes;

    //创建人
    private String createBy;

    private Integer state;

}
