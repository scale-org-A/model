package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @ClassName: ModelAPpPapramsDTO
 * @description: 应用持久化流程参数
 * @author: qi.yilai
 * @create: 2025-02-24 15:12
 */
@Data
public class ModelAppParamsDTO {

    /**
     *
     */
    private Long id;
    /**
     * 应用id
     */
    private Long appId;
    /**
     * 参数名称
     */
    private String name;
    /**
     * 参数code
     */
    private String column;
    /**
     * 参数值
     */
    private String value;
    /**
     * 参数说明
     */
    private String desc;
    /**
     * 参数类型
     */
    private String type;
    /**
     * 参数格式  如果type= timestamp、date
     */
    private String pattern;
}