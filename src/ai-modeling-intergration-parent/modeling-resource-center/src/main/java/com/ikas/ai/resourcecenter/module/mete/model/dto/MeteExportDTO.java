package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

/**
 * @Classname MeteImportDTO
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/7/19 20:05
 * @Created by chen.junhong
 */
@Data
public class MeteExportDTO {

    /**
     * 测点编码
     */
    private String meteCode;

    /**
     * 测点名称
     */
    private String meteName;

    /**
     * 源点
     */
    private String sourcePoint;

    /**
     * 单位
     */
    private String unit;

    /**
     * 测点类型
     */
    private String meteType;

    private String valueL;

    private String valueLL;

    private String valueH;

    private String valueHH;

    /**
     * 厂站机组
     */
    private String plantStationUnitId;

    /**
     * 通用点名
     */
    private String plantStationPointId;

    //机组名称
    private String plantStationUnitName;

    //通用点名名称
    private String plantStationPointName;

    private String result = "成功";
}
