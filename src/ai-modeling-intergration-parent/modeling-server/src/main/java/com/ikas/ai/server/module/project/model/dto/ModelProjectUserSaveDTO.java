package com.ikas.ai.server.module.project.model.dto;


import lombok.Data;

/**
 *
 */
@Data
public class ModelProjectUserSaveDTO {
    //用户ID
    private Long userId;
    //1是管理权限  2是使用权限 3是只读权限
    private Integer type;
}
