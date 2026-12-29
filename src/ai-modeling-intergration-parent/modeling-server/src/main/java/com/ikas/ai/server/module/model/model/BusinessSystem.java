package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

/**
 * 业务系统
 * @author: wang.qining
 * @date: 2023/10/23 14:56
 */
@Data
@TableName(value = "t_model_business_system")
public class BusinessSystem extends BaseEntity<Long, BusinessSystem> {
    @TableField(value = "name")
    private String name;
    @TableField(value = "description")
    private String description;
    @TableField(value = "url")
    private String url;
    @TableField(value = "image_url")
    private String imageUrl;
    @TableField(value = "is_top")
    private Integer isTop;
    @TableField(exist = false)
    private Integer appCount;
}
