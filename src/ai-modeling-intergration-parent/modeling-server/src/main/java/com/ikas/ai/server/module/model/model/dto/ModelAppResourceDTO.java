package com.ikas.ai.server.module.model.model.dto;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ModelAppResourceDTO {

    private Long tenantId;

    private Long projectId;

    //应用id
    private Long appId;

    private Long flowInstanceId;

    public String getAppNames() {
        String instance = tenantId + "_" + projectId + "_" + appId + "_" + flowInstanceId;
        return instance;
    }

}
