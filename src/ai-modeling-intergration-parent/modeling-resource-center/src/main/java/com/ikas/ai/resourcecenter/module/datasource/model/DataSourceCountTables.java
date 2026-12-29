package com.ikas.ai.resourcecenter.module.datasource.model;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import java.io.Serializable;

/**
 * (DataSourceCountTables)表实体类
 *
 * @author makejava
 * @since 2023-09-23 17:10:22
 */
@TableName("t_data_source_count_tables")
public class DataSourceCountTables extends Model<DataSourceCountTables> {

    //对应数据源id
    @TableId(type = IdType.ASSIGN_ID)
    private Long dataSourceId;
    //数据库类别
    private String databaseType;
    //数据库名称
    private String databaseName;
    //数据源对应的表数量
    private Integer tableCount;
    //更新时间
    private Date updateTime;
    //租户id
    private Long tenantId;


    public Long getDataSourceId() {
        return dataSourceId;
    }

    public void setDataSourceId(Long dataSourceId) {
        this.dataSourceId = dataSourceId;
    }

    public String getDatabaseType() {
        return databaseType;
    }

    public void setDatabaseType(String databaseType) {
        this.databaseType = databaseType;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public Integer getTableCount() {
        return tableCount;
    }

    public void setTableCount(Integer tableCount) {
        this.tableCount = tableCount;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }


}

