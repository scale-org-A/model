package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

/**
 * 驱动管理类
 *
 * @TableName t_data_driver
 */
@Data
@TableName(value = "t_data_driver")
public class Driver extends BaseEntity<Long, Driver> {

    /**
     * 用户ID
     */
    private String name;

    /**
     * 数据源类型
     */
    private String type;

    /**
     * 驱动类
     */
    @TableField(value = "driver_class")
    private String driverClass;

    /**
     * 描述
     */
    @TableField(value = "`desc`")
    private String desc;

    /**
     * 数据源url前缀
     */
    @TableField(value = "url_prefix")
    private String urlPrefix;


    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        Driver other = (Driver) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getName() == null ? other.getName() == null : this.getName().equals(other.getName()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
                && (this.getDriverClass() == null ? other.getDriverClass() == null : this.getDriverClass().equals(other.getDriverClass()))
                && (this.getDesc() == null ? other.getDesc() == null : this.getDesc().equals(other.getDesc()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getName() == null) ? 0 : getName().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getDriverClass() == null) ? 0 : getDriverClass().hashCode());
        result = prime * result + ((getDesc() == null) ? 0 : getDesc().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(getId());
        sb.append(", name=").append(name);
        sb.append(", createTime=").append(getCreateTime());
        sb.append(", type=").append(type);
        sb.append(", driverClass=").append(driverClass);
        sb.append(", desc=").append(desc);
        sb.append("]");
        return sb.toString();
    }
}