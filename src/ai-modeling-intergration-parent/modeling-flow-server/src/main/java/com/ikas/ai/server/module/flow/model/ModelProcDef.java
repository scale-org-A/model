package com.ikas.ai.server.module.flow.model;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 流程
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:20
 * @Version: 1.0.0
 **/
@TableName(value = "t_model_proc_def", autoResultMap = true)
@Data
public class ModelProcDef {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private Long modelProjectId;

    private String content;

    private Long currentProcInstanceId;

    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject flowResource;

    private String mode;

    @TableField(value = "`change`")
    private Boolean change;

    private Integer cycleTimes;

    private String calcType;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long tenantId;
}
