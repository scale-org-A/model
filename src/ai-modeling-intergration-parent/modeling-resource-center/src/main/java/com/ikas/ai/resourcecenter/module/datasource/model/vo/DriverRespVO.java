package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

@Data
public class DriverRespVO extends BaseEntity<String, DriverRespVO> {

    /**
     * 用户ID
     */
    private String name;

    /**
     * 数据源类型
     */
    private String type;

    /**
     * 驱动类
     */
    private String driverClass;

    /**
     * 描述
     */
    private String desc;

    /**
     * 数据源url前缀
     */
    private String urlPrefix;

    /**
     * dialect
     */
    private String sqlDialect;

    /**
     * 适配器
     */
    private String adapterClass;

    /**
     * 驱动文件名称
     */
    private String fileName;
}
