package com.ikas.ai.common.model;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 工作组成员表(WorkGroupUser)表实体类
 *
 * @author makejava
 * @since 2023-07-04 17:11:46
 */
@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "t_sys_work_group_user")
public class WorkGroupUser extends Model<WorkGroupUser> {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @TableField(value = "work_group_id")
    private Long workGroupId;

    @TableField(value = "user_id")
    @NotNull(message = "用户ID必填")
    private Long userId;

    @TableField(value = "user_name")
    @NotBlank(message = "用户账号必填")
    private String userName;

    @TableField(value = "real_name")
    @NotBlank(message = "用户姓名必填")
    private String realName;

    @TableField(value = "tenant_id")
    private Long tenantId;

}

