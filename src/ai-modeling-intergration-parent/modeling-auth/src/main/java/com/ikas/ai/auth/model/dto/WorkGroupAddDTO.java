package com.ikas.ai.auth.model.dto;

import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.model.WorkGroupUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;


@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class WorkGroupAddDTO extends WorkGroup {
    //负责人账号
    //@NotEmpty(message = "负责人账号信息必填")
    private List<String> managerUserNames;
    //负责人真实姓名
    //@NotEmpty(message = "负责人姓名信息必填")
    private List<String> managerRealNames;
    //负责人手机集合
    //@NotEmpty(message = "负责人手机信息必填")
    private List<String> managerTels;
    //工作组成员
    private List<WorkGroupUser> list;

}
