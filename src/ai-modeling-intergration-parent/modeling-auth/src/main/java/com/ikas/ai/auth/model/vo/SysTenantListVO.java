package com.ikas.ai.auth.model.vo;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class SysTenantListVO implements Serializable {

    private String tenantName;

    private Long tenantId;

    private String tenantNo;

    private List<String> tenantAdminList;

}
