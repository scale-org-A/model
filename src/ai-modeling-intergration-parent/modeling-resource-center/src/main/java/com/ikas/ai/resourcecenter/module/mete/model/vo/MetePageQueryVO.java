package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class MetePageQueryVO implements Serializable {

    private Long id;

    private String meteId;

    private Integer state;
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

    /**
     * 测点来源
     */
    private String meteSource;

    /**
     * 厂站ID
     */
    private Long plantStationId;

    private Long plantStationUnitId;
    /**
     * 机组名称
     */
    private String plantStationUnitName;

    /**
     * 通用测点id
     */
    private Long plantStationPointId;
    /**
     * 通用测点名称
     */
    private String plantStationPointName;

    private String valueL;

    private String valueLL;

    private String valueH;

    private String valueHH;

    private Date createTime;

    private String datasourceName;

    private String sourceStrategy;

    private String timeColumn;

    private String tableName;

    private String columnName;

}
