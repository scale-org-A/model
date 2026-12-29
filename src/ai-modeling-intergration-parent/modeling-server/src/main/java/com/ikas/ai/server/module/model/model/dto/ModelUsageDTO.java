package com.ikas.ai.server.module.model.model.dto;


import lombok.Data;

import java.io.Serializable;

/**
 * 模型应用调用监测返回对象
 *
 * @author lv.yi
 */
@Data
public class ModelUsageDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String username;

    /**
     * IP
     */
    private String ip;

    /**
     * 总次数
     */
    private Long total;

    /**
     * 成功次数
     */
    private Long success;

    /**
     * 成功率
     */
    private Double successRate;

    /**
     * 失败次数
     */
    private Long error;

    /**
     * 失败率
     */
    private Double errorRate;
}