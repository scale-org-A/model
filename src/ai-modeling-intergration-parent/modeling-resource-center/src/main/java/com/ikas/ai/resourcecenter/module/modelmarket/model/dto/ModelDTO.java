package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ModelDTO {

    /**
     * 模型id
     */
    private Long id;
    private Long modelId;

    private Long tenantId;

    /**
     * 模型名称
     */
    private String name;

    private Long modelProcDefId;

    private Long modelProcInstanceId;

    private Long modelProcNodeId;

    /**
     * 模型类型id
     */
    private Long modelTypeId;

    /**
     * 父模型类型id
     */
    private Long parentModelTypeId;



    /**
     * 模型类型名称
     */
    private String modelTypeName;

    private String modelProcNodeName;

    protected String createBy;

    protected Date createTime;

    /**
     * 模型来源 0：平台构建，1：外部导入
     */
    private Integer modelSource;

    /**
     * 模型审核状态
     */
    private Integer modelAuditStatus;


    /**
     * 模型是否来自授权，0：否，1：是
     */
    private Integer isAuthorize;

    /**
     * 授权范围
     */
    private List<ModelAuthorizeRangeDTO> modelAuthorizeRangeList;

}

