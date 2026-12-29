package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author: wang.qining
 * @date: 2023/6/27 14:37
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@TableName("t_mete_mete")
public class Mete extends BaseEntity<Long, Mete> {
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
     * 源点
     */
    private String sourcePoint;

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
     * 厂站ID
     */
    @TableField("plant_station_id")
    private Long plantStationId;

    /**
     * 厂站机组id
     */
    @TableField(value = "plant_station_unit_id",updateStrategy = FieldStrategy.IGNORED)
    private Long plantStationUnitId;

    /**
     * 通过点名id
     */
    @TableField(value = "plant_station_point_id",updateStrategy = FieldStrategy.IGNORED)
    private Long plantStationPointId;

    /**
     * 厂站机组名称
     */
    @TableField("plant_station_unit_name")
    private String plantStationUnitName;

    /**
     * 通过点名名称
     */
    @TableField("plant_station_point_name")
    private String plantStationPointName;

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
    private String datasourceName;

    /**
     * 关联数据库名
     */
    @TableField
    private String databaseName;

    /**
     * 关联表名
     */
    @TableField
    private String tableName;

    /**
     * 时间列
     */
    private String timeColumn;

    /**
     * 映射列
     */
    @TableField
    private String columnName;

    /**
     * 关联策略
     */
    private SourceStrategyEnum sourceStrategy;

    /**
     * 标签字段
     */
    private String tagField;

    /**
     * 数据源关联状态
     * 0：未关联
     * 1：已关联
     */
    private Integer state;

    /**
     * 针对数据源存储的真实数据源id
     */
    @TableField("associate_datasource_id")
    private Long associateDatasourceId;

    //测点值
    @TableField(exist = false)
    private Object meteValue;

}
