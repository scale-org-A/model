package com.ikas.ai.auth.model.dto;

import com.ikas.ai.common.model.SysUser;
import com.tangzc.mpe.bind.metadata.annotation.BindField;
import com.tangzc.mpe.bind.metadata.annotation.JoinCondition;
import lombok.Data;

import java.io.Serializable;

@Data
public class SysDepartQueryDTO implements Serializable {

    private Long parentId;
    /**机构/部门名称*/
    private String departName;
    /**机构编码*/
    private String orgCode;
    /**手机号*/
    private String mobile;
    /**传真*/
    private String fax;
    /**地址*/
    private String address;
    /**备注*/
    /**状态（1启用，0不启用）*/
    private Integer status;
    /**
     * 负责人用户ID
     */
    private Long directorUser;
    //负责人名字
    @BindField(entity = SysUser.class,field = "realName",conditions = @JoinCondition(selfField = "directorUser",joinField = "id"))
    private Long directorUserName;
    //租户id
    private Long tenantId;
}
