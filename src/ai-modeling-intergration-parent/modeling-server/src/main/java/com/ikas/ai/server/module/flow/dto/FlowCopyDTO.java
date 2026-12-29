package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class FlowCopyDTO implements Serializable {
    //流程名称
    @NotBlank(message = "流程名称必填")
    private String flowName;
    //内容
    @NotBlank(message = "流程内容必填")
    private String content;
}
