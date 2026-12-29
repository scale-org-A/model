package com.ikas.ai.server.module.project.model.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class ModelProjectJoinProcDef implements Serializable {

    private Long id;

    private String name;

    private String description;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private String imgUrl;

    //1是管理权限  2是使用权限 3是只读权限
    private Integer type;

    //流程数量
    private Integer procDefCount;

}
