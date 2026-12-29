package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Description: 子流程模板
 * @Author: qi.yilai
 * @Date: 2023/7/15 12:12
 * @Version: 1.0.0
 **/
@Data
public class SubFlowTemplateDTO {

    /**
     * 模板内容
     */
    @NotEmpty(message = "模板内容不能为空")
    private String content;

    /**
     * 模板名称
     */
    @NotEmpty(message = "模板名称不能为空")
    private String name;

    /**
     * 模板目标
     */
    private String description;

    /**
     * 模板类型
     */
    @NotNull(message = "模板类型不能为空")
    private Integer type;

    /**
     * 输出参数，json
     */
    @NotEmpty(message = "输出不能为空")
    String output;
    /**
     * 输入参数，json
     */
    @NotEmpty(message = "输入不能为空")
    String input;
}
