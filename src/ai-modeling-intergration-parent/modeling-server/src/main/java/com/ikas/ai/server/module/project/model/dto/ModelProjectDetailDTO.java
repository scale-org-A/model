package com.ikas.ai.server.module.project.model.dto;

import com.ikas.ai.server.module.data.entity.DataSet;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author cui.haodong
 */
@Data
@Builder
public class ModelProjectDetailDTO {

    private List<DataSet> dataSets;

    private List<ModelProcDef> modelProcDefs;
}
