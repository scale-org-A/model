package com.ikas.ai.auth.model.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2024/8/9 14:09
 */
@Data
public class SysTenantComponentDTO implements Serializable {
    /**
     * 租户id
     */
    @NotNull(message = "租户必填")
    private Long tenantId;
    /**
     * 所选组件列表，由于在建模平台中内置组件的数据是在前端维护的，所以这里就存储组件的typeName字段，然后和前端做映射
     */
    @NotEmpty(message = "所选组件不能为空")
    private List<String> selectList;
}
