package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * @desc: 厂站信息
 * @author: wx
 * @date: 2023/10/30 17:59
 * @version: V1.0
 */
@Getter
@Setter
@TableName("t_plant_station")
public class PlantStation extends BaseEntity<Long, PlantStation> {

    @TableField(value = "`name`")
    private String name;

    /**
     * 厂站类型
     */
    @TableField(value = "`type`")
    private String type;

    /**
     * 厂站描述
     */
    @TableField(value = "`desc`")
    private String desc;

    /**
     * 状态：0无效、1有效、2删除
     */
    private Integer state;

}
