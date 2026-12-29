package com.ikas.ai.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysTenantReqDTO implements Serializable {

    private Long id;

    @NotBlank(message = "租户名必填")
    private String name;
    /**
     * 租户编号
     */
    private String tenantNo;
    /**
     * 联系人名称
     */
    private String contactName;
    /**
     * 联系人手机号
     */
    private String contactMobile;

    @NotBlank(message = "租户有效期必填")
    private String usefulLife;
    /**
     * 租户过期时间
     */
    private Date expireTime;

    @NotEmpty(message = "账号信息必填")
    private List<Admin> list;
    //部门id
    private Long departId;
    //uuid
    private String uuid;

    @Data
    public class Admin{
        private Long userId;
        //账号
        @NotBlank(message = "管理员账号必填")
        private String tenantAccount;
        //密码
        @NotBlank(message = "管理员密码必填")
        private String tenantPwd;
        //手机
        //@NotBlank(message = "管理员手机必填")
        private String tenantTel;
    }
}
