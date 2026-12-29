package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@Data
public class DataCollectionReqDTO {

    @NotEmpty(message = "数据集名称必填")
    String collection;

    Integer pageNum=1;
    Integer pageSize=10;
    /**
     * 流程实例id
     */
    @NotBlank( message = "流程实例id不能为空")
    private Long modelProcInstanceId;
    /**
     * 流程id
     */
    @NotBlank( message = "流程id不能为空")
    private Long modelProcDefId;

    /**
     * 流程节点id
     */
    @NotBlank( message = "流程节点id不能为空")
    private Long modelProcNodeId;
}
