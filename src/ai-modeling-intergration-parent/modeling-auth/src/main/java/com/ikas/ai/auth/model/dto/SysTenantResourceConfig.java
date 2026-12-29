package com.ikas.ai.auth.model.dto;

import lombok.Data;

@Data
public class SysTenantResourceConfig {
    //配置类型，self:租户本身，app:应用
    private String configType;

    //磁盘容量
    private Integer diskSize;

    private String sparkCpu;

    private String executeCpu;
    //qps
    private Integer qps;

}
