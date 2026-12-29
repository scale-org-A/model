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
 * @Description: 参数预警类型推断
 * @Author: qi.yilai
 * @Date: 2023/10/20 18:51
 * @Version: 1.0.0
 **/
@Component
public class ParamWarnTypeInfer implements TypeInfer {
    private static final String INPUT_VAR = "input_var";
    private static final String PREDICTION = "prediction";
    private static final String SUFFIX_AI_CODE = "_ai_code";
    private static final String SUFFIX_CHANGE = "_change";
    private static final String SUFFIX_RESIDUAL = "_residual";
    private static final String SUFFIX_SCORE = "_score";
    private static final String SUFFIX_PAR_CODE = "_par_code";

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        List<ColumnTypeDTO> list = getCommonInputColumnType(preNodeType);
        String inputVar = getParamValue(preNodeType, INPUT_VAR);
        list.add(new ColumnTypeDTO(PREDICTION, DataTypeEnum.FLOAT.getCode()));
        list.add(new ColumnTypeDTO(inputVar + SUFFIX_AI_CODE, DataTypeEnum.INT.getCode()));
        list.add(new ColumnTypeDTO(inputVar + SUFFIX_CHANGE, DataTypeEnum.FLOAT.getCode()));
        list.add(new ColumnTypeDTO(inputVar + SUFFIX_RESIDUAL, DataTypeEnum.FLOAT.getCode()));
        list.add(new ColumnTypeDTO(inputVar + SUFFIX_SCORE, DataTypeEnum.INT.getCode()));
        list.add(new ColumnTypeDTO(inputVar + SUFFIX_PAR_CODE, DataTypeEnum.INT.getCode()));
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.PARAM_WARN;
    }
}
