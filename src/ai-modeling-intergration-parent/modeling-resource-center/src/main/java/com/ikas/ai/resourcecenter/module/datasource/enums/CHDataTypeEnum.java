package com.ikas.ai.resourcecenter.module.datasource.enums;

/**
 * @desc: clickhouse数据类型枚举
 * @author: wx
 * @date: 2023/7/11 13:49
 * @version: V1.0
 */
public enum CHDataTypeEnum {
    UInt8, UInt16, UInt32, UInt64, UInt128, UInt256,
    Int8, Int16, Int32, Int64, Int128, Int256,
    Float32, Float64,
    Date, Date32, DateTime, DateTime64,
    UUID, String,
    Bool
}
