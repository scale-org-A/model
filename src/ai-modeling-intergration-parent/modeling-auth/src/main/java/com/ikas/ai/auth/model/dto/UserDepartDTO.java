package com.ikas.ai.auth.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class UserDepartDTO implements Serializable {

    @NotNull(message = "部门ID必填")
    private Long departId;

    //@NotBlank(message = "部门编码必填")
    private String deptCode;

    @NotEmpty(message = "用户列表必填")
    private List<Long> userIds;

}
