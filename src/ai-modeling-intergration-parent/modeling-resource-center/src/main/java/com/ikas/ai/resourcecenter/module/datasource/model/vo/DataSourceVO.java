package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class DataSourceVO<T> {

    private Long id;

    private Long tenantId;

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据源类型
     */
    private DataSourceTypeEnum type;

    /**
     * 数据源子类型 根据数据源类型 往下细分
     */
    private String subType;

    /**
     * 连接状态：0异常,1正常
     */
    private Integer linkState;

    /**
     * 使用状态：1启用,0禁用
     */
    private Integer useState;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 扩展字段：比如目录类型这里放文件数量
     */
    private String extend;

    /**
     * 数据源配置信息
     */
    private T config;

    private String createBy;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String updateBy;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

}