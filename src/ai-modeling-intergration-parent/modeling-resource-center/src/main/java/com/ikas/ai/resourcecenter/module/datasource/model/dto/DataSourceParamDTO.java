package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class DataSourceParamDTO implements Serializable {

    /**
     * 数据源id
     */
    private Long id;

    /**
     * 数据源名称
     */
    @NotBlank(message = "名称必填")
    private String name;

    /**
     * 数据源类型
     */
    @NotNull(message = "类型必填")
    private DataSourceTypeEnum type;

    /**
     * 子类型  jdbc子类型
     */
    private String subType;

    /**
     * 所属组织id
     */
    private Long orgId;

    /**
     * 数据源配置信息
     */
    @NotBlank(message = "配置信息必填")
    private String config;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 父级id
     */
    private Long parentId;

    /**
     * 是否是文件夹
     */
    private Boolean isFolder;

    /**
     * 索引
     */
    private Double index;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 连接状态 RunningStateEnum  0:异常，1:正常
     */
    private Integer linkState;
}
