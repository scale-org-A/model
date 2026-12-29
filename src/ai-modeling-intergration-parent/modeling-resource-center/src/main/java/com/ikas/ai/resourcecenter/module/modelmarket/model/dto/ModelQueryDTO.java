package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;


import com.ikas.ai.common.model.base.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class ModelQueryDTO extends PageInfo {

    private Long tenantId;


    private Long loginUserId;
    /**
     * 登录用户
     */
    private String loginUserName;

    /**
     * 审核状态
     */
    private Integer modelAuditStatus;

    /**
     * 模型名称
     */
    private String name;

    /**
     * 模型类别
     */
    private Integer modelCategory;

    /**
     * 模型类型id
     */
    private Long modelTypeId;
}

