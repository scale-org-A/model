package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 变量设定推断
 * @Author: qi.yilai
 * @Date: 2023/10/20 11:26
 * @Version: 1.0.0
 **/
@Component
public class VariableSetTypeInfer implements TypeInfer {
    private static final String VARIABLE_SETTINGS = "variable_settings";
    private static final String INPUT_VARIABLES = "input_variables";
    private static final String OUTPUT_VARIABLES = "output_variables";
    private static final String KEEP_VARIABLES = "keep_variables";
    private static final String VALUE = "value";


    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        List<ColumnTypeDTO> list = getCommonInputColumnType(preNodeType);
        Map<String, String> column2Type = list.stream().collect(Collectors.toMap(ColumnTypeDTO::getColumnName, ColumnTypeDTO::getType));

        String variableSetting = getParamValue(preNodeType, VARIABLE_SETTINGS);
        JSONObject jsonObject = JSONObject.parseObject(variableSetting);

        List<String> columnNames = Lists.newArrayList();

        JSONObject inputJsonObject = jsonObject.getJSONObject(INPUT_VARIABLES);
        columnNames.addAll(inputJsonObject.getJSONArray(VALUE).toJavaList(String.class));

        JSONObject outputJsonObject = jsonObject.getJSONObject(OUTPUT_VARIABLES);
        columnNames.addAll(outputJsonObject.getJSONArray(VALUE).toJavaList(String.class));

        JSONObject keepJsonObject = jsonObject.getJSONObject(KEEP_VARIABLES);
        columnNames.addAll(keepJsonObject.getJSONArray(VALUE).toJavaList(String.class));

        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        List<ColumnTypeDTO> columnTypeDTOS = columnNames.stream().map(name -> {
            String type = column2Type.get(name);
            ColumnTypeDTO columnTypeDTO = new ColumnTypeDTO(name, type);
            return columnTypeDTO;
        }).collect(Collectors.toList());
        commonTypeInferRespDTO.put(DATA_FRAME_NAME, columnTypeDTOS);
        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.VARIABLE_SET;
    }
}
