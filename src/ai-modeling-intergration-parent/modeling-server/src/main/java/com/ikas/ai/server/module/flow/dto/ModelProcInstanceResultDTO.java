package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.server.module.flow.model.ModelProcNode;
import lombok.Data;

import java.util.List;

@Data
public class ModelProcInstanceResultDTO {


    private Long modelProcNodeId;

    private ModelProcNode modelProcNode;

    private List<String> resultCollections;
}
