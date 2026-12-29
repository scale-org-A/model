package com.ikas.ai.server.common.column;

import lombok.Data;

/**
 * @Description: 数据源列类型
 * @Author: qi.yilai
 * @Date: 2022/11/3 17:19
 * @Version: 1.0.0
 **/
@Data
public class ColumnType {

    private String columnName;

    private String type;

    /**
     * 时间类型才存在该属性
     */
    private String pattern;
}
