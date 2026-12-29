package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelLibraryListVO implements Serializable {


    private Long id;
    private String name;
    private String label;
    private String filePath;
    private String fileName;
//    private Long modelProcDefId;
//    private Long modelProcInstanceId;
//    private Long modelProcNodeId;
//    private Long modelProjectId;
}
