package com.ikas.ai.server.module.flow.dto;

import com.google.common.collect.Maps;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 通用类型推导返回DTO
 * @Author: qi.yilai
 * @Date: 2023/10/19 15:55
 * @Version: 1.0.0
 **/
@Data
public class CommonTypeInferRespDTO {
    public static final CommonTypeInferRespDTO NOT_SUPPORT = new CommonTypeInferRespDTO(false, Maps.newHashMap());

    private boolean support = true;

    private Map<String, List<ColumnTypeDTO>> columns = Maps.newHashMap();

    public CommonTypeInferRespDTO() {
    }

    public CommonTypeInferRespDTO(boolean support, Map<String, List<ColumnTypeDTO>> columns) {
        this.support = support;
        this.columns = columns;
    }

    public void put(String dataFrameName, List<ColumnTypeDTO> list) {
        columns.put(dataFrameName, list);
    }
}
