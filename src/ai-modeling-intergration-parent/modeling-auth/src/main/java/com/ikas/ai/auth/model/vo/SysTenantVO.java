package com.ikas.ai.auth.model.vo;

import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.SysTenantMenu;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;


@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class SysTenantVO extends SysTenant {

    //租户账号列表
    private List<SysTenantAccount> list;

    private Map<String, List<SysTenantResourceVO>> resources;

    private List<SysTenantMenu> authList;

    private List<String> componentAuthList ;

    @Data
    public class SysTenantAccount{
        private Long userId;
        private String tenantAccount;
        private String tenantPwd;
        private String tenantTel;
    }
}
