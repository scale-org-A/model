package com.ikas.ai.server.module.project.model.dto;


import lombok.Data;

/**
 *
 */
@Data
public class ModelProjectUserUpdateDTO {

    /**
     * 工程成员ID
     */
    private Long id;
    //工程ID
    private Long modelProjectId;
    //用户ID
    private Long userId;
    //1是管理权限  2是使用权限 3是只读权限
    private Integer type;
}
