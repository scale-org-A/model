package com.ikas.ai.resourcecenter.module.dataset.configs;

import com.ikas.ai.resourcecenter.module.datasource.enums.CHDataTypeEnum;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: wang.qining
 * @date: 2024/11/25 9:48
 */
public class ClickHouseTypeMappingConfig {
    private static final Map<String, CHDataTypeEnum> MAPPING = new HashMap<>();

    static {
        MAPPING.put("string", CHDataTypeEnum.String);
        MAPPING.put("date", CHDataTypeEnum.Date);
        MAPPING.put("timestamp", CHDataTypeEnum.DateTime);
        MAPPING.put("boolean", CHDataTypeEnum.Bool);
        MAPPING.put("double", CHDataTypeEnum.Float64);
        MAPPING.put("float", CHDataTypeEnum.Float32);
        MAPPING.put("int", CHDataTypeEnum.Int32);
        MAPPING.put("bigint", CHDataTypeEnum.Int64);
    }

    public static CHDataTypeEnum typeMapping(String originalType) {
        return MAPPING.getOrDefault(originalType.toLowerCase(), CHDataTypeEnum.String);
    }
}
