package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description: 变量设定推断
 * @Author: qi.yilai
 * @Date: 2023/10/20 11:26
 * @Version: 1.0.0
 **/
@Component
public class DataPartitionTypeInfer implements TypeInfer {
    private String TRAIN_DATA_FRAME_NAME = "train_table_name";
    private String TEST_DATA_FRAME_NAME = "test_table_name";

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        TypeInferRequestDTO.TypeItem typeItem = preNodeType.getPreNodeTypes().get(0);
        List<ColumnTypeDTO> list = typeItem.getColumns();
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        commonTypeInferRespDTO.put(TRAIN_DATA_FRAME_NAME, list);
        commonTypeInferRespDTO.put(TEST_DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_PARTITION;
    }
}
