package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 数据集引用表
 * @Author: qi.yilai
 * @Date: 2023/11/14 16:37
 * @Version: 1.0.0
 **/
@TableName("t_model_table_reference")
@Data
public class ModelTableReference extends Model {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String tableName;

    private int tableNameType;

    private Long referenceId;

    private Integer referenceType;

    private Date createTime;
}
