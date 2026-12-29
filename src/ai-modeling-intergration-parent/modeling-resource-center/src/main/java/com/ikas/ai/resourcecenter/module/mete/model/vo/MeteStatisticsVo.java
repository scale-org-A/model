package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

/**
 * @author: wang.qining
 * @date: 2023/7/10 9:59
 */
@Data
public class MeteStatisticsVo {

    private Long id;

    /**
     * 测点id(原始数据id)
     */
    @TableField("mete_id")
    private String meteId;

    /**
     * 测点编码
     */
    @TableField("mete_code")
    private String meteCode;

    /**
     * 测点名称
     */
    @TableField("mete_name")
    private String meteName;

    /**
     * 单位
     */
    @TableField("unit")
    private String unit;

    /**
     * 测点类型
     */
    @TableField("mete_type")
    private String meteType;

    /**
     * 机组类型
     */
    @TableField("set_type")
    private String setType;

    /**
     * 专业
     */
    @TableField("profession")
    private String profession;

    /**
     * 测点来源
     */
    @TableField("mete_source")
    private String meteSource;

    @TableField("value_l")
    private String valueL;

    @TableField("value_ll")
    private String valueLL;

    @TableField("value_h")
    private String valueH;

    @TableField("value_hh")
    private String valueHH;

    /**
     * 数据类型：水电、火电、电网（预留字段）
     */
    @TableField("data_type")
    private String dataType;

    /**
     * 关联数据源ID
     */
    @TableField
    private Long datasourceId;

    /**
     * 关联表名
     */
    @TableField
    private String tableName;

    /**
     * 数据源关联状态
     * 0：未关联
     * 1：已关联
     */
    private Integer state;

    /**
     * 平均值
     */
    private Double avgValue;

    /**
     * 最大值
     */
    private Double maxValue;

    /**
     * 最小值
     */
    private Double minValue;

    /**
     * 越线数
     */
    private Integer crossLineCount;

    /**
     * 当前值
     */
    private List<Double> crossLineValueList;

    /**
     * 时间
     */
    private String Date;

    /**
     * 当前值
     */
    private String currentValue;

    /**
     * 越限类型
     */
    private String crossLineType;
}
