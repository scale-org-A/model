package com.ikas.ai.resourcecenter.module.datasource.model.vo;

import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;


/**
 * 数据源视图实体
 *
 * @author dbh
 */
@Data
public class DSRespVO extends BaseEntity<String, DSRespVO> {

    /**
     * 数据源名称
     */
    private String name;

    /**
     * 数据源类型  : JDBC , FILE , API, DIR, STREAM
     */
    private String type;

    /**
     * 数据源子类型
     */
    private String subType;

    /**
     * 数据库连接地址
     */
    private String url;

    /**
     * 数据源状态 : 正常,异常
     */
    private Integer status;

    /**
     * 是否启用：0:停用,1:启用
     */
    private Integer opened;

    /**
     * 备注信息
     */
    private String remark;

}
