package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Description: 回归预测类型推断
 *
 *      新增一列 "prediction"
 *
 * @Author: qi.yilai
 * @Date: 2023/10/20 15:30
 * @Version: 1.0.0
 **/
@Component
public class PredictorAndScoreTypeInfer implements TypeInfer {
    private static final String PREDICTION = "prediction";

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        List<ColumnTypeDTO> list = getCommonInputColumnType(preNodeType);
        list.add(new ColumnTypeDTO(PREDICTION, DataTypeEnum.FLOAT.getCode()));
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.PREDICTOR_AND_SCORER;
    }
}
