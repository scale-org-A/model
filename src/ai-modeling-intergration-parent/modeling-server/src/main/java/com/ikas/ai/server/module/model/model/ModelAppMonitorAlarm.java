package com.ikas.ai.server.module.model.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 告警
 *
 * @author lv.yi
 */
@TableName(value = "t_model_app_monitor_alarm", autoResultMap = true)
@Data
public class ModelAppMonitorAlarm extends BaseEntity<Long, ModelAppMonitorAlarm> implements Serializable {

    /**
     * 告警时间
     */
    private Date alarmTime;

    /**
     * 告警级别
     */
    private Integer alarmLevel;

    /**
     * 告警名称
     */
    private String alarmName;

    /**
     * 是否发布1已发布0未发布
     */
    private Integer publishStatus;

    /**
     * 应用类型1批处理 2流处理 3同步处理
     */
    private Integer appType;

    /**
     * 工程id
     */
    private Long projectId;

    private String projectName;

    /**
     * 流程id
     */
    private Long flowId;
    private String flowName;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}