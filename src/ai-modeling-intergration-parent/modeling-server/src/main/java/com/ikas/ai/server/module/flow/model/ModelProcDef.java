package com.ikas.ai.server.module.flow.model;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.ikas.ai.handler.SetStringHandler;
import lombok.Data;

import java.util.Date;
import java.util.Set;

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

    /**
     * 禁止更新，执行流程产生的流程实例由model-flow-server更新，避免覆盖
     */
    @TableField(updateStrategy = FieldStrategy.NEVER)
    private Long currentProcInstanceId;

    private String mode;

    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject flowResource;

    private String inferType;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataSourceIds;

    @TableField(typeHandler = SetStringHandler.class)
    private Set<String> dataViewIds;

    @TableField(value = "`change`")
    private Boolean change;

    private Integer cycleTimes;

    private String calcType;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long tenantId;
}
