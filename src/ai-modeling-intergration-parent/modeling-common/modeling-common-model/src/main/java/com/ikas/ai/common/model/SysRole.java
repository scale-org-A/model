package com.ikas.ai.common.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import javax.validation.constraints.NotBlank;

@Data
@SuperBuilder
@Accessors(chain = true)
@TableName("t_sys_role")
@AllArgsConstructor
@NoArgsConstructor
public class SysRole extends BaseEntity<Long,SysRole> {

    private String type;

    @NotBlank(message = "用户角色名称不能为空")
    private String name;
    /**
     * 权限字符
     */
    @TableField(value = "permission")
    private String permission;
    /**
     * 权限范围
     */
    @TableField(value = "auth_range")
    private String authRange;
    /**
     * 数据权限
     */
    @TableField(value = "datarule")
    private String datarule;
    /**
     * 备注
     */
    private String remark;

    /**
     * 是否是他人创建
     */
    @TableField(exist = false)
    private Boolean isShare;

}
