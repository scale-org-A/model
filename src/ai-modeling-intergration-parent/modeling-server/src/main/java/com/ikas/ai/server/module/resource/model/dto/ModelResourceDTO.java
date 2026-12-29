package com.ikas.ai.server.module.resource.model.dto;

import lombok.Data;

@Data
public class ModelResourceDTO {

    private Long tenantId;

    private Long projectId;

    private Long objectId;

    private Long flowId;

    private Long appId;

}
