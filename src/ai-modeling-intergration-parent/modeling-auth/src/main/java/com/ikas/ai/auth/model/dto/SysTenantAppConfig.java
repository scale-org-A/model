package com.ikas.ai.auth.model.dto;

import lombok.Data;

@Data
public class SysTenantAppConfig {

    private String configType;

    private Integer actuator;

    private Integer diskSize;

    private String sparkCpu;

    private String executeCpu;

    private Integer qps;

    private String type;


}
