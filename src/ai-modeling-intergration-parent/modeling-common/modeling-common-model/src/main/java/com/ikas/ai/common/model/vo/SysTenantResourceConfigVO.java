package com.ikas.ai.common.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class SysTenantResourceConfigVO implements Serializable {

    private Long tenantId;
    private String actuator;
    private String diskSize;
    private String sparkCpu;
    private String qps;
    private String executeCpu;
    private String type;

}
