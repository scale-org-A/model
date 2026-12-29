package com.ikas.ai.resourcecenter.module.dataset.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetTypeEnum;
import lombok.Data;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:43
 * @version: V1.0
 */
@Data
@TableName(value = "t_data_set_resource")
public class DataSet extends BaseEntity<Long, DataSet> {
    @TableField(value = "name")
    private String name;
    @TableField(value = "type")
    private DataSetTypeEnum type;
    @TableField(value = "source_type")
    private DataSetSourceTypeEnum sourceType;
    @TableField(value = "version_no")
    private String versionNo;
    @TableField(value = "descr")
    private String descr;

    /**
     * sql配置暂存sql
     */
    @TableField(value = "temp_sql")
    private String tempSql;

    /**
     * 数据集查询sql
     */
    @TableField(value = "query_sql")
    private String querySql;

    /**
     * 判断是否为创建者 只用于页面输出 不进行持久化
     */
    @TableField(exist = false)
    private Boolean isCreater;
    @TableField(value = "local_table_name")
    private String localTableName;
    @TableField(value = "cluster_table_name")
    private String clusterTableName;
    /**
     * 基础配置，用于存储可视化配置的json串
     */
    @TableField(value = "basic_setting")
    private String basicSetting;
    /**
     * 高级配置，用于存储sql配置填写的sql
     */
    @TableField(value = "superior_setting")
    private String superiorSetting;
    /**
     * 所属数据源ID
     */
    @TableField(value = "source_id")
    private Long sourceId;
    /**
     * 主数据源名称
     */
    @TableField(value = "main_database")
    private String mainDatabase;
}
