package com.ikas.ai.auth.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class UserListReqDTO extends PageInfo {

    private String userName;

    private String realName;

    private String phone;

    private String email;

    private Long orgId;

    private Long groupId;

    private String startTime;

    private String endTime;
}
