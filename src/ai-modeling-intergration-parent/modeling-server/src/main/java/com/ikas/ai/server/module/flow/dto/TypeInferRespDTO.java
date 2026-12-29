package com.ikas.ai.server.module.flow.dto;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * @Description: 类型推导返回DTO
 * @Author: qi.yilai
 * @Date: 2023/10/19 15:55
 * @Version: 1.0.0
 **/
@Data
public class TypeInferRespDTO {
    public static final TypeInferRespDTO NOT_SUPPORT = new TypeInferRespDTO(false, Lists.newArrayList());

    private boolean support = true;

    private List<ColumnTypeDTO> columns;

    public TypeInferRespDTO(boolean support, List<ColumnTypeDTO> columns) {
        this.support = support;
        this.columns = columns;
    }

    public TypeInferRespDTO() {
    }
}
