package com.ikas.ai.auth.model.vo;


import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.common.model.SysDict;
import com.ikas.ai.common.model.SysDictItem;
import com.ikas.ai.common.model.SysPosition;
import com.tangzc.mpe.bind.metadata.annotation.BindField;
import com.tangzc.mpe.bind.metadata.annotation.JoinCondition;
import lombok.Data;

import java.util.Date;

/**
 * user前后端交互类
 */
@Data
public class SysUserVO {

    private Long id;

    private String userName;

    private String realName;

    private Long orgId;

    private Long orgCode;

    private Long tenantId;

    private String tenantName;

    private Long postId;

    private Long groupId;

    private String groupName;

    /**
     * 拼接角色名称
     */
    private String userRoles;

    /**
     * 部门
     */
    @BindField(entity = SysDepart.class, field = "departName", conditions = @JoinCondition(selfField = "orgId",joinField = "id"))
    private String depart;

    /**
     * 岗位
     */
    @BindField(entity = SysPosition.class, field = "name", conditions = @JoinCondition(selfField = "postId",joinField = "id"))
    private String post;
    /**
     * 性别
     */
    private Integer gender;

    private String genderCN;

    private  String phone;

    private String email;

    private Integer status;

    private String statusCN;

    private Date lastLoginTime;
    //是否是租户管理员
    private Integer isTenantAdmin;

    private Date createTime;

}
