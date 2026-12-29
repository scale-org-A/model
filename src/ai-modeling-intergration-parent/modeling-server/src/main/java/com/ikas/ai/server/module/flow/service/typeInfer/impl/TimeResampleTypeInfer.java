package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author: xu.yi
 * @create time: 2023/11/27
 * @Description: 重采样类型推断
 * 状态：完成
 * 结果：支持，根据resample_column和select_columns推断
 */
@Component
public class TimeResampleTypeInfer implements TypeInfer {
    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
        Set<String> columns = new HashSet<>();
        columns.add(getParamValue(preNodeType, "resample_column"));
        columns.addAll(Arrays.asList(getParamValue(preNodeType, "select_columns").split(",")));

        List<ColumnTypeDTO> preColumns = getCommonInputColumnType(preNodeType);
        List<ColumnTypeDTO> list = new ArrayList<>();
        preColumns.stream().forEach(columnTypeDTO -> {
            if (columns.contains(columnTypeDTO.getColumnName())) {
                list.add(columnTypeDTO);
            }
        });
        commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);

        return commonTypeInferRespDTO;
    }

    @Override
    public NodeType type() {
        return NodeType.TIME_RESAMPLE;
    }
}