package com.ikas.ai.server.module.resource.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 资源使用查询
 */
@Data
public class ResourceUseQuery implements Serializable {

    //名称
    private String name;
    //发布情况
    private Boolean isPublish;
    //应用类型
    private Integer appType;
    //工程id
    private Long projectId;
    //告警级别
    private Integer level;
    //租户id
    private Long tenantId;
    //状态
    private Integer status;

}
