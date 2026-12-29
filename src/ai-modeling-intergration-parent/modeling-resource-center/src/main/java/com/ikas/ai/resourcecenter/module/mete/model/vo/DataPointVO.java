package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Getter;
import lombok.Setter;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/8/1 13:56
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 测点id(原始数据id)
     */
    private String meteId;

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
     * 机组类型
     */
    private String setType;

    /**
     * 专业
     */
    private String profession;

    /**
     * 测点来源
     */
    private String meteSource;
    /**
     * 所属机组
     */
    private String plantStationUnitName;
    /**
     * 通用点名
     */
    private String plantStationPointName;

    private String valueL;

    private String valueLL;

    private String valueH;

    private String valueHH;

    /**
     * 数据类型：水电、火电、电网（预留字段）
     */
    private String dataType;

    /**
     * 总数
     */
    private Long total;

    /**
     * 平均值
     */
    private Double avg;

    /**
     * 最大值
     */
    private Double max;

    /**
     * 最小值
     */
    private Double min;

    /**
     * 越界数
     */
    private Integer out;

}
