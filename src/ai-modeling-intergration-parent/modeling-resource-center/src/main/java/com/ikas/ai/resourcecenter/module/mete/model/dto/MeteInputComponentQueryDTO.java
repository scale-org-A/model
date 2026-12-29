package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: 测点输入组件查询
 * @author: qyl
 * @date: 2024年8月14日15:52:02
 * @version: V1.0
 */
@Getter
@Setter
public class MeteInputComponentQueryDTO {
    /**
     * 厂站
     */
    private Long plantStationId;

    /**
     * 测点编号或者名称
     */
    private String meteCode;

    /**
     * 通用点名
     */
    private List<Long> plantStationPointIds;

    /**
     * 机组id
     */
    private List<Long> plantStationUnitIds;

    /**
     * 测点类型
     */
    private List<String> meteTypes;

    private Integer page= 1;

    private Integer size = 10;
}
