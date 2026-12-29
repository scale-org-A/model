package com.ikas.ai.auth.model.vo;

import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.model.WorkGroupUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class WorkGroupDetailVO extends WorkGroup {

    //工作组成员
    private List<WorkGroupUser> list;

}
