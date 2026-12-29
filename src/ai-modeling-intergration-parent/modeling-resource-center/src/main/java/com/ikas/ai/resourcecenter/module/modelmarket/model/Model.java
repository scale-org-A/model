package com.ikas.ai.resourcecenter.module.modelmarket.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@TableName("t_model")
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Model extends BaseEntity<Long, Model> {

    /**
     * 模型名称
     */
    private String name;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 文件名称
     */
    private String fileName;

    private Long modelProcDefId;

    private Long modelProcInstanceId;

    private Long modelProcNodeId;

    /**
     * 1=上传 2=流程产生
     */
    private Long type;

    private String modelProcNodeName;

    /**
     * 模型审核状态
     */
    @TableField(exist = false)
    private Integer modelAuditStatus;


    /**
     * 模型来源 1：外部导入, -1建模生成
     */
    private Integer modelSource;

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

