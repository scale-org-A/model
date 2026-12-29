package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
@Accessors(chain = true)
public class ResourceChildVO implements Serializable {

    private Long tenantId;

    private String tenantName;

    private Map<String,Object> keyValue;

}
