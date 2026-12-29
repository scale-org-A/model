package com.ikas.ai.auth.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户信息
 * @author: dbh
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_tenant")
@AllArgsConstructor
@NoArgsConstructor
public class SysTenant implements Serializable {

    //主键
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    protected Long id;

    /**
     * 名称
     */
    @NotBlank(message = "租户名必填")
    private String name;
    /**
     * 租户编号
     */
    @TableField(value = "tenant_no")
    private String tenantNo;
    /**
     * 联系人名称
     */
    @TableField(value = "contact_name")
    private String contactName;
    /**
     * 联系人手机号
     */
    @TableField(value = "contact_mobile")
    private String contactMobile;

    /**
     * 租户状态（0初始状态 1正常 2禁用 3初始化失败 99销毁）
     */
    private Integer status;
    /**
     * 有效期-年
     */
    @TableField(value = "useful_life")
    @NotBlank(message = "租户有效期必填")
    private String usefulLife;
    /**
     * 租户过期时间
     */
    @TableField(value = "expire_time")
    private Date expireTime;

    //创建人
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    protected String createBy;
    //创建时间
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    protected Date createTime;
    //修改人
    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    protected String updateBy;
    //修改时间
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    protected Date updateTime;

    /**
     * 状态名称
     */
    @TableField(exist = false)
    private String statusCN;
}
