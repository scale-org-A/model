package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import cn.hutool.core.util.StrUtil;
import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/11 13:57
 * @version: V1.0
 */
@Getter
@Setter
public class TableDefinitionDTO {

    private String cluster;

    private String database;

    private String localTableName;

    private String clusterTableName;

    private Map<String, CHDataTypeEnum> columns = new LinkedHashMap<>(16);

    private String engine = "MergeTree";

    private String primaryKey;

    private String orderBy;

    public void addColumnDefines(String[] columnNames) {
        for (String name : columnNames) {
            addColumnDefine(name, CHDataTypeEnum.String);
        }
    }

    public void addColumnDefine(String column, CHDataTypeEnum dataType) {
        if (StrUtil.isBlank(column)) {
            throw new RuntimeException("标题列出现空行");
        }
        columns.put(column, dataType);
    }

    public String getColumnDefines() {
        return columns.entrySet().stream().map(i -> {
            if (CHDataTypeEnum.Float64 == i.getValue()) {
                return "`" + i.getKey() + "` Nullable(" + i.getValue().name() + ")";
            }
            return "`" + i.getKey() + "` " + i.getValue().name();
        }).collect(Collectors.joining(","));
    }

}
