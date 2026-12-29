package com.ikas.ai.server.module.flow.service.typeInfer.impl;

import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;
import com.ikas.ai.server.module.flow.service.typeInfer.TypeInfer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author: xu.yi
 * @create time: 2024/1/10
 * @Description: 数值转时间类型推断
 * 状态：完成
 * 推断结果：根据组件设置决定是新增一列还是替换原来的时间列
 */
@Component
public class StampToDatetimeTypeInfer implements TypeInfer {
    private final String APPEND = "append";
    private final String REPLACE = "replace";

    @Override
    public CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        List<TypeInferRequestDTO.TypeItem> preTypes = preNodeType.getPreNodeTypes();
        if (CollectionUtil.isEmpty(preTypes)) {
            return CommonTypeInferRespDTO.NOT_SUPPORT;
        }
        TypeInferRequestDTO.TypeItem typeItem = preTypes.get(0);
        String select_columns = getParamValue(preNodeType, "select_columns");
        String postProcess = getParamValue(preNodeType, "post_process");
        String suffix = getParamValue(preNodeType, "suffix");
        if (typeItem.getInMark().equals(COMMON_MARK)) {
            List<ColumnTypeDTO> list = typeItem.getColumns();
            CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
            if(REPLACE.equals(postProcess)){
                commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
                return commonTypeInferRespDTO;
            }else if(APPEND.equals(postProcess)){
                ColumnTypeDTO columnType = new ColumnTypeDTO(select_columns + suffix, DataTypeEnum.TIMESTAMP.getCode());
                list.add(columnType);
                commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
                return commonTypeInferRespDTO;
            }else {
                throw new BusinessException("不支持的类型推断");
            }
        } else {
            return CommonTypeInferRespDTO.NOT_SUPPORT;
        }
    }

    @Override
    public NodeType type() {
        return NodeType.STAMP_TO_DATETIME;
    }
}