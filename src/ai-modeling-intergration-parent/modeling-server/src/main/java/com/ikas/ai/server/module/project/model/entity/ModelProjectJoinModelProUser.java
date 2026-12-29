package com.ikas.ai.server.module.project.model.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ModelProjectJoinModelProUser implements Serializable {


    private Long id;

    private String name;

    private String description;

    private String imgUrl;

    private Date createTime;

    private Date updateTime;

    private String creator;

    /**
     * 1是管理权限  2是使用权限 3是只读权限
     */
    private Integer type;
}
