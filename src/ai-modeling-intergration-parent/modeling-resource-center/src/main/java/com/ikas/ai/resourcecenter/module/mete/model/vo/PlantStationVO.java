package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class PlantStationVO implements Serializable {

    private Long id;
    /**
     * 名称
     */
    private String name;

    /**
     * 厂站描述
     */
    private String desc;

    /**
     * 机组数量
     */
    private Integer unitNum;

    /**
     * 通用点名数量
     */
    private Integer pointNum;

}
