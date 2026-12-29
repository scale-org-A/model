package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @Description: 流程日志
 * @Author: qi.yilai
 * @Date: 2022/8/22 18:16
 * @Version: 1.0.0
 **/
@TableName("t_model_proc_log_all")
@Data
public class ModelProcLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long modelProcInstanceId;

    private Long modelProcDefId;

    private Long modelProcNodeId;

    private Long modelProcNodeInstanceId;

    private Byte type;

    private String log;

    private String invokeParams;

    private String result;

    private Integer status;

    private Date createTime;
}
