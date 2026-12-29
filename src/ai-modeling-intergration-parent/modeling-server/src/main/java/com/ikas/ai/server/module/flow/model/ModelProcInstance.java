package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.framework.enums.FlowStatus;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * @Description: 流程实例model
 * @Author: qi.yilai
 * @Date: 2022/8/17 14:14
 * @Version: 1.0.0
 **/
@Data
@TableName("t_model_proc_instance")
public class ModelProcInstance {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 流程id
     */
    private Long modelProcDefId;

    private Integer status;

    private Byte type;

    private Byte appType;

    private String flowType;

    private Date startTime;

    private Date endTime;

    private String startNodeId;

    private String endNodeId;

    private Integer currentCycleTimes;

    private Date createTime;

    private Date updateTime;

    private Long creator;

    private Long tenantId;

    public boolean isExecuting() {
        return Objects.equals(status, FlowStatus.CREATED.getStatus()) || Objects.equals(status, FlowStatus.READY.getStatus())
                || Objects.equals(status, FlowStatus.STARTING.getStatus()) || Objects.equals(status, FlowStatus.PAUSE.getStatus());
    }
}
