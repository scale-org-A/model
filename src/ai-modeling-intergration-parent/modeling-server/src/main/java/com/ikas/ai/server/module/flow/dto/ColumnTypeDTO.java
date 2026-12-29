package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

/**
 * @Description: 字段类型结构
 * @Author: qi.yilai
 * @Date: 2023/10/19 17:59
 * @Version: 1.0.0
 **/
@Data
public class ColumnTypeDTO {

    private String columnName;

    private String type;

    public ColumnTypeDTO(String columnName, String type) {
        this.columnName = columnName;
        this.type = type;
    }

    public ColumnTypeDTO() {
    }
}
