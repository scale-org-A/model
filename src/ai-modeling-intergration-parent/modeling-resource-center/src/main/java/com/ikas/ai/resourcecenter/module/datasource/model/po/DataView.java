package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 视图实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_data_view")
public class DataView extends BaseEntity<Long, DataView> {

    /**
     * 视图名称
     */
    private String name;

    private String description;

    /**
     * 机构id （目前没有）
     */
    private Long orgId;

    /**
     * 数据源id
     */
    @TableField(value = "source_id")
    private Long sourceId;

    /**
     * 执行脚本
     */
    private String script;

    /**
     * 视图类别（sql及表）
     */
    private String type;

    private String model;

    private String config;

    /**
     * 父目录id
     */
    @TableField(value = "parent_id")
    private String parentId;

    /**
     * 是否文件夹
     */
    @TableField(value = "is_folder")
    private Boolean folder;

    private Double indexNum;

    /**
     * 状态
     */
    private Byte status;

}