package com.ikas.ai.resourcecenter.module.modelmarket.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ModelLibraryVO implements Serializable {

    private String label;

    private List<ModelLibraryListVO> children;

    /**
     * 0:本工程生成的模型，1：来源于资源中心
     */
    private Integer modelSource;
    /**
     * 资源中心的model
     */
    private ModelLibraryListVO resourceModel;
}
