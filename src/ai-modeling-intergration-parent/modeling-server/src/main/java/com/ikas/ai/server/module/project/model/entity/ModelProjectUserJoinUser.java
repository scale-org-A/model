package com.ikas.ai.server.module.project.model.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelProjectUserJoinUser implements Serializable {

    private Long id;

    private Long userId;

    private String userName;

    private String realName;

    private String roleName;

    //1是管理权限  2是使用权限 3是只读权限
    private Integer type;
}
