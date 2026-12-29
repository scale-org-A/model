package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 业务系统和应用关联表
 * @author: wang.qining
 * @date: 2023/10/24 13:47
 */
@Data
@TableName(value = "t_model_business_system_app")
public class BusinessSystemApp implements Serializable {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField(value = "business_system_id")
    private Long businessSystemId;

    @TableField(value = "app_id")
    private Long appId;

    private Integer type;
}
