package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @ClassName: ModelAppParams
 * @description: 应用持久化流程参数
 * @author: qi.yilai
 * @create: 2025-02-24 15:12
 */
@TableName("t_model_app_params")
@Data
public class ModelAppParams {

    private static final long serialVersionUID = 1L;

    /**
     *
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 应用id
     */
    private Long appId;
    /**
     * 参数名称
     */
    @TableField("`name`")
    private String name;
    /**
     * 参数code
     */
    @TableField("`column`")
    private String column;
    /**
     * 参数值
     */
    @TableField("`value`")
    private String value;
    /**
     * 参数说明
     */
    @TableField("`desc`")
    private String desc;
    /**
     * 参数类型
     */
    @TableField("`type`")
    private String type;
    /**
     * 参数格式  如果type= timestamp、date
     */
    @TableField("`pattern`")
    private String pattern;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     *
     */
    private Date updateTime;
}