package com.ikas.ai.server.module.data.enums;

import com.ikas.ai.enums.BaseEnum;
import lombok.AllArgsConstructor;

/**
 * 数据库类型
 */
@AllArgsConstructor
public enum DataSourceTypeEnum implements BaseEnum<DataSourceTypeEnum, Integer> {

    CLICK_HOUSE(1, "ClickHouse"),
    OTHER_DATASOURCE(2, "OtherDataSource"),
    ;

    private final Integer code;
    private final String desc;


    @Override
    public Integer code() {
        return code;
    }

    @Override
    public String desc() {
        return desc;
    }
}
