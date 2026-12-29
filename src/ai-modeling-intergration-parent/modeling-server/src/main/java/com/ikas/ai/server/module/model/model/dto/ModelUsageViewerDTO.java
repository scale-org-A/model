package com.ikas.ai.server.module.model.model.dto;


import lombok.Data;

import java.io.Serializable;

/**
 * 模型应用调用监测视图返回对象
 *
 * @author lv.yi
 */
@Data
public class ModelUsageViewerDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 时间戳
     */
    private Long time;

    /**
     * 成功次数
     */
    private Long success;

    /**
     * 失败次数
     */
    private Long error;

    /**
     * 最大时长
     */
    private Long max;

    /**
     * 最小时长
     */
    private Long min;

    /**
     * 平均时长
     */
    private Double avg;
}