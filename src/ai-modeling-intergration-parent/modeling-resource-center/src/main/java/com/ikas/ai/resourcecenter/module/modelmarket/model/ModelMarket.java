package com.ikas.ai.resourcecenter.module.modelmarket.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author: xu.yi
 * @create time: 2023/8/9
 * @Description: 资源中心中的模型实体类
 */
@TableName("t_model_market")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ModelMarket extends BaseEntity<Long, ModelMarket> {
    /**
     * 模型名称
     */
    private String name;

    /**
     * 模型描述
     */
    private String modelDesc;

    /**
     * 模型格式
     */
    private String modelExtension;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件名称
     */
    private String fileName;


    /**
     * 1=上传 2=流程产生
     */
    private Long type;


    /**
     * 模型审核状态
     */
    private Integer modelAuditStatus;
    /**
     * 模型审核意见
     */
    private String auditComment;

    /**
     * 模型来源 0：平台构建，1：外部导入
     */
    private Integer modelSource;

    /**
     * 模型类别 0：分类，1：回归，2：聚类，3：时序，4：关联
     */
    private Integer modelCategory;

    /**
     * 模型类别名称与modelCategory对应
     */
    private String modelCategoryDesc;

    /**
     * 模型类型id
     */
    @TableField(exist = false)
    private Long modelTypeId;

    /**
     * 模型是否来自授权，0：否，1：是
     */
    @TableField(exist = false)
    private Integer isAuthorize;

}
