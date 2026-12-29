package com.ikas.ai.server.module.model.model.entity;

import lombok.Data;

import java.util.Date;

@Data
public class ModelJoinConfig {

    private Long id;

    private String name;

    private String filePath;

    private String fileName;

    private Date createTime;

    private Date updateTime;

    private String creator;

    private Long modelProcDefId;

    private Long modelProcInstanceId;

    private Long modelProcNodeId;

    private Integer type;

    private String modelProcNodeName;

    /**
     * 建模工程id
     */
    private Long modelProjectId;

    private String paramValue;

}

