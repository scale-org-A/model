package com.ikas.ai.auth.model.dto;

import com.ikas.ai.common.model.SysUser;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class UserGroupDTO implements Serializable {

    @NotNull(message = "部门ID必填")
    private Long groupId;

    //@NotEmpty(message = "用户列表必填")
    private List<Long> userIds;

    private List<SysUser> users;

}
