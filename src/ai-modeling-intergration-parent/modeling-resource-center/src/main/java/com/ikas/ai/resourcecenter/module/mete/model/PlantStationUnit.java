package com.ikas.ai.resourcecenter.module.mete.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;

/**
 * 厂站机组表(PlantStationUnit)表实体类
 *
 * @author makejava
 * @since 2024-06-06 14:18:43
 */
@TableName(value = "t_plant_station_unit")
public class PlantStationUnit extends Model<PlantStationUnit> {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;
    //机组名称
    private String name;
    //机组描述
    private String description;
    //厂站ID
    @TableField(value = "plant_station_id")
    private Long plantStationId;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getPlantStationId() {
        return plantStationId;
    }

    public void setPlantStationId(Long plantStationId) {
        this.plantStationId = plantStationId;
    }


}

