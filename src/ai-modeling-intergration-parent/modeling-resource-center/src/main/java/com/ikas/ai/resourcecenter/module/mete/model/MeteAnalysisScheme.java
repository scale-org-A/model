package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;


/**
 * 测点对比分析方案表(MeteAnalysisScheme)表实体类
 *
 * @author makejava
 * @since 2024-06-12 14:14:56
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@TableName(value = "t_mete_analysis_scheme")
@AllArgsConstructor
@NoArgsConstructor
public class MeteAnalysisScheme extends BaseEntity<Long, MeteAnalysisScheme> {

    //方案名称
    private String name;
    //统计类型，0： 通用点名， 1： 时间颗粒
    private Integer analysisType = 0;
    //x轴，多个逗号拼接
    @TableField(value = "column_x")
    private String columnX;
    //y轴，多个逗号拼接
    @TableField(value = "column_y")
    private String columnY;
    //厂站id
    @TableField(value = "plant_station_id")
    private Long plantStationId;

    // 新增树形结构字段
    private Long parentId = 0L;   // 默认根目录
    private Integer nodeType; // 0-文件夹，1-对比方案
    private String path;          // 树路径

    private Integer sortOrder;

    @TableField("is_locked")
    private Boolean locked = false;

    @TableField("locked_by")
    private String lockedBy;

}

