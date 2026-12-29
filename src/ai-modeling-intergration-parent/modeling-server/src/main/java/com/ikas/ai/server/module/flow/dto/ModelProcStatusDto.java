package com.ikas.ai.server.module.flow.dto;

import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.model.ModelProcNodeHistory;
import lombok.Data;

import java.util.List;

/**
 * @Description: 流程状态的dto
 * @Author: qi.yilai
 * @Date: 2022/8/23 13:45
 * @Version: 1.0.0
 **/
@Data
public class ModelProcStatusDto {

    // 流程状态
    private ModelProcInstance modelProcInstance;

    // 流程节点的状态
    private List<ModelProcNodeExec> nodeExecs;

    // 节点id
    private List<ModelProcNodeHistory> nodes;
}
