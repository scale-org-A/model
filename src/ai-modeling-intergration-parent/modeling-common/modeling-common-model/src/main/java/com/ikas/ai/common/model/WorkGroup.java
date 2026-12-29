package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@SuperBuilder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "t_sys_work_group")
public class WorkGroup extends BaseEntity<Long,WorkGroup> {

    //工作组名
    @NotBlank(message = "工作组名称必填")
    private String name;
    //工作组编码
    @NotBlank(message = "工作组编码必填")
    private String code;
    //部门id
    @TableField(value = "org_id")
    @NotNull(message = "部门ID必填")
    private Long orgId;
    //部门编码
    @TableField(value = "org_code")
    //@NotBlank(message = "部门编码必填")
    private String orgCode;
    //部门名称
    @TableField(exist = false)
    private String orgName;
    //状态 0未启用  1启用
    private Integer status = 1;
    //负责人账号
    private String  manager;
    //负责人名称
    @TableField(value = "manager_cn")
    private String managerCN;
    //负责人电话
    @TableField(value = "manager_tel")
    private String managerTel;
    //工作组说明
    private String description;

}
