package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ModelLibraryVO implements Serializable {

    private String label;

    private List<ModelLibraryListVO> children;
}
