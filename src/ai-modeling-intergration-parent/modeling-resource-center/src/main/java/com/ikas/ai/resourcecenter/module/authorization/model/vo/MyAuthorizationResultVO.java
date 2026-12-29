package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class MyAuthorizationResultVO implements Serializable {
    private Long id;
    //对象id，关联的是授权主体主键
    private Long objectId;
    //授权主体状态
    private Integer status;
    //授权资源名称
    private String name;
    //资源类型code
    private String type;
    //类型名称
    private String typeCN;
    //授权类型
    private String authType;
    //最近授权时间
    public Date authTime;
}
