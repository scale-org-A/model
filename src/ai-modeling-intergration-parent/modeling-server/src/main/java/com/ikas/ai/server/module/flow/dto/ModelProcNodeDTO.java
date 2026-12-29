package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.server.module.flow.model.ModelProcNodeType;
import com.ikas.ai.server.module.flow.model.NodeConfigTemplate;
import lombok.Data;

import java.util.List;

@Data
public class ModelProcNodeDTO {

    private ModelProcNodeType modelProcNodeType;

    private List<NodeConfigTemplate> nodeConfigTemplateList;
}
