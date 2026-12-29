package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import lombok.Data;

/**
 * 数据源分页查询
 *
 * @author dbh
 */
@Data
public class DataSourceQueryDTO extends PageInfo {

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据源类型
     */
    private DataSourceTypeEnum type;

    /**
     * 子类型
     */
    private String subType;

    /**
     * 数据源状态
     */
    private Integer useState;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 建模中心文件目录，fileAndDirUnionQuery=1 时，查询【文件导入】和【目录导入】
     */
    private Integer fileAndDirUnionQuery;

}
