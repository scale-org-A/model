package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class MyAuthorizationVO implements Serializable {

    private Long id;
    private String type;
    private String typeName;
    private Long objectId;
    private String name;
    public boolean isPublic;
    public Date updateTime;
    private String authType;
    private Long orgId;
    private Long roleId;
    private Long groupId;
    private Long userId;
}
