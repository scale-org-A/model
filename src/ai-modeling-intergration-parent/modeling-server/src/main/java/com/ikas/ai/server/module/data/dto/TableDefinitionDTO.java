package com.ikas.ai.server.module.data.dto;

import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @desc: 表定义
 * @author: wx
 * @date: 2023/7/11 13:57
 * @version: V1.0
 */
@Getter
@Setter
public class TableDefinitionDTO {
    private static final String COLUMN_NULLABLE = "Nullable(%s)";

    private String cluster;

    private String database;

    private String localTableName;

    private String clusterTableName;

    private Map<String, CHDataTypeEnum> columns = new LinkedHashMap<>(16);

    private Map<String, Boolean> columnNullable = new LinkedHashMap<>(16);

    private String engine = "MergeTree";

    private String primaryKey;

    private String orderBy;

    public void addColumnDefines(String[] columnNames) {
        for (String name : columnNames) {
            columns.put(name, CHDataTypeEnum.String);
        }
    }

    public void addColumnDefine(String column, CHDataTypeEnum dataType) {
        columns.put(column, dataType);
    }

    public String getColumnDefines() {
        return columns.entrySet().stream().map(i -> {
            String columnName = "`" + i.getKey() + "` ";
            String type;
            if (i.getValue() == CHDataTypeEnum.Decimal32) {
                type = i.getValue().name() + "(3)";
            } else if (i.getValue() == CHDataTypeEnum.Decimal64) {
                type = i.getValue().name() + "(5)";
            } else if (i.getValue() == CHDataTypeEnum.Decimal128) {
                type = i.getValue().name() + "(10)";
            } else {
                type = i.getValue().name();
            }
            boolean nullable = Objects.isNull(columnNullable.get(i.getKey())) ? false : columnNullable.get(i.getKey());
            if (nullable) {
                return columnName + String.format(COLUMN_NULLABLE, type);
            } else {
                return columnName + type;
            }
        }).collect(Collectors.joining(","));
    }

}
