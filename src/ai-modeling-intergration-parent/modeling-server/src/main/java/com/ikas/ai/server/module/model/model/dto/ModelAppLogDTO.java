package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @Description: 应用日志查询
 * @Author: qi.yilai
 * @Date: 2024/8/19 15:49
 * @Version: 1.0.0
 **/
@Data
public class ModelAppLogDTO {

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;

    /**
     * 只查看错误
     */
    private Boolean onlyError;

    /**
     * 内容模糊查询
     */
    private String content;
}
