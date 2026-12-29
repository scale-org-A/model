package com.ikas.ai.server.module.data.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

/**
 * @author: wang.qining
 * @date: 2023/9/15 13:52
 */
@Data
@TableName(value = "t_data_set_reference")
public class DataSetReference extends Model<DataSetReference> {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("table_name")
    private String tableName;

    @TableField("reference_count")
    private Integer referenceCount;

    //创建时间
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    protected Date createTime;

    //修改时间
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    protected Date updateTime;
}
