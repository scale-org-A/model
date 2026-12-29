package com.ikas.ai.server.module.flow.service.typeInfer;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.module.flow.dto.ColumnTypeDTO;
import com.ikas.ai.server.module.flow.dto.CommonTypeInferRespDTO;
import com.ikas.ai.server.module.flow.dto.TypeInferRequestDTO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 类型推断
 * @Author: qi.yilai
 * @Date: 2023/10/20 11:23
 * @Version: 1.0.0
 **/
public interface TypeInfer {
    String COMMON_MARK = "DATA";
    String DATA_FRAME_NAME = "table_name";

    String PARAM_NAME = "paramName";
    String PARAM_VALUE = "paramValue";

    /**
     * 类型推断
     *
     * @param preNodeType
     * @return
     */
    default CommonTypeInferRespDTO handleTypeInfer(TypeInferRequestDTO preNodeType) {
        List<TypeInferRequestDTO.TypeItem> preTypes = preNodeType.getPreNodeTypes();
        if (CollectionUtil.isEmpty(preTypes)) {
            return CommonTypeInferRespDTO.NOT_SUPPORT;
        }
        TypeInferRequestDTO.TypeItem typeItem = preTypes.get(0);
        if (typeItem.getInMark().equals(COMMON_MARK)) {
            List<ColumnTypeDTO> list = typeItem.getColumns();
            CommonTypeInferRespDTO commonTypeInferRespDTO = new CommonTypeInferRespDTO();
            commonTypeInferRespDTO.put(DATA_FRAME_NAME, list);
            return commonTypeInferRespDTO;
        } else {
            return CommonTypeInferRespDTO.NOT_SUPPORT;
        }
    }

    /**
     * 获取通用列
     *
     * @param preNodeType
     * @return
     */
    default List<ColumnTypeDTO> getCommonInputColumnType(TypeInferRequestDTO preNodeType) {
        List<TypeInferRequestDTO.TypeItem> preTypes = preNodeType.getPreNodeTypes();
        TypeInferRequestDTO.TypeItem typeItem = preTypes.get(0);
        if (typeItem.getInMark().equals(COMMON_MARK)) {
            List<ColumnTypeDTO> list = typeItem.getColumns();
            return list;
        } else {
            throw new BusinessException("输入标记存在问题");
        }
    }

    default Map<String,String> getCommonInputColumnTypeMap(TypeInferRequestDTO preNodeType) {
        List<ColumnTypeDTO> commonInputColumnType = getCommonInputColumnType(preNodeType);
        HashMap<String,String> map = new HashMap<>();
        for (ColumnTypeDTO columnTypeDTO : commonInputColumnType) {
            map.put(columnTypeDTO.getColumnName(), columnTypeDTO.getType());
        }
        return map;
    }

    /**
     * 解析 配置里面的数据
     *
     * @param preNodeType
     * @param paramName
     * @return
     */
    default String getParamValue(TypeInferRequestDTO preNodeType, String paramName) {
        JSONArray jsonArray = preNodeType.getNodeConfig();
        for (JSONObject jsonObject : jsonArray.toJavaList(JSONObject.class)) {
            if (Objects.equals(jsonObject.getString(PARAM_NAME), paramName)) {
                return jsonObject.getString(PARAM_VALUE);
            }
        }
        throw new BusinessException(String.format("无法读取配置属性%s", paramName));
    }

    /**
     * 算子类型
     * @return
     */
    NodeType type();
}
