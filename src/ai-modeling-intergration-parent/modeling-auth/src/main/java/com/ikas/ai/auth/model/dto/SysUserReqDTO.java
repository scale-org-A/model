package com.ikas.ai.auth.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class SysUserReqDTO implements Serializable {

    private Long id;
    @NotBlank(message = "用户账号必填")
    private String userName;
    //密码
    private String password;
    //@NotBlank(message = "姓名必填")
    private String realName;
    //@NotBlank(message = "部门ID必填")
    private Long orgId;
    //职位id
    private Long postId;
    //工作组id
    private Long groupId;

    private Integer gender;

    private String phone;

    private String email;

    private Integer status;

    private String address;

    private String uuid;
    /**
     * 描述信息
     */
    private String description;

    @NotEmpty(message = "角色ID必填")
    private List<String> roleIds;

}
