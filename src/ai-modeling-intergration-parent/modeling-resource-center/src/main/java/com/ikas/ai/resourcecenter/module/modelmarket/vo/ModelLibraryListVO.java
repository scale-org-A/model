package com.ikas.ai.resourcecenter.module.modelmarket.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelLibraryListVO implements Serializable {


    private Long id;
    private String name;
    private String label;
    private String filePath;
    private String fileName;
    private Long modelFileId;

    /**
     * 模型审核状态
     */
    private Integer modelAuditStatus;
}
