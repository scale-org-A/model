package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
@Accessors(chain = true)
public class ResourceUseChild implements Serializable {

    private Long projectId;

    private String projectName;

    private Map<String,Object> keyValue;

}
