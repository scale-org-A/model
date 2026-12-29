package com.ikas.ai.resourcecenter.module.modelmarket.model.dto;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2023/8/9
 * @Description: TODO
 */
@Data
public class ModelMarketDTO {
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

    /**
     * 模型类型id
     */
    private Long modelTypeId;

    /**
     * 父模型类型id
     */
    private Long parentModelTypeId;

    /**
     * 模型类别 0：分类，1：回归，2：聚类，3：时序，4：关联
     */
    private Integer modelCategory;
    /**
     * 类别描述
     */
    private String modelCategoryDesc;


    /**
     * 模型类型名称
     */
    private String modelTypeName;

    /**
     * 模型描述
     */
    private String modelDesc;

    protected String createBy;

    protected Date createTime;

    /**
     * 模型来源 0：平台构建，1：外部导入
     */
    private Integer modelSource;

    /**
     * 模型格式
     */
    private String modelExtension;

    /**
     * 模型审核状态
     */
    private Integer modelAuditStatus;
    /**
     * 模型审核意见
     */
    private String auditComment;

    /**
     * 模型是否来自授权，0：否，1：是
     */
    private Integer isAuthorize;

    /**
     * 授权范围
     */
    private List<ModelAuthorizeRangeDTO> modelAuthorizeRangeList;
}
