package com.ikas.ai.server.module.flow.enums;

import com.google.common.collect.Sets;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.server.module.data.enums.CHDataTypeEnum;

import java.util.Set;

/**
 * @Description: clickhouse类型映射约定的pyspark类型
 *
 *      pyspark类型如下：
 *
 *      spark sql 类型：datatype_map =
 *     {
 *     "string": "文本型(Str)",
 *     "date": "日期时间(Date)",
 *     "timestamp": "日期时间(Timestamp)",
 *     "boolean": "数值(Bool)",
 *     "double": "数值型(Double)",
 *     "float": "数值型(Float)",
 *     "int": "数值型(Int)",
 *     "bigint": "数值型(Long)",
 *     }
 *
 * @Author: qi.yilai
 * @Date: 2023/10/19 16:52
 * @Version: 1.0.0
 **/
public enum CHDataType2PythonTypeEnum {

    INT(Sets.newHashSet(CHDataTypeEnum.UInt8, CHDataTypeEnum.UInt16, CHDataTypeEnum.UInt32,
            CHDataTypeEnum.Int8, CHDataTypeEnum.Int16, CHDataTypeEnum.Int32), DataTypeEnum.INT),

    LONG(Sets.newHashSet(CHDataTypeEnum.UInt64, CHDataTypeEnum.UInt128, CHDataTypeEnum.UInt256,
         CHDataTypeEnum.Int64, CHDataTypeEnum.Int128, CHDataTypeEnum.Int256), DataTypeEnum.INT),

    FLOAT(Sets.newHashSet(CHDataTypeEnum.Float32), DataTypeEnum.DOUBLE),

    DOUBLE(Sets.newHashSet(CHDataTypeEnum.Float64, CHDataTypeEnum.Decimal, CHDataTypeEnum.Decimal32, CHDataTypeEnum.Decimal64, CHDataTypeEnum.Decimal128), DataTypeEnum.DOUBLE),

    DATE(Sets.newHashSet(CHDataTypeEnum.Date, CHDataTypeEnum.Date32), DataTypeEnum.DATE),

    DATETIME(Sets.newHashSet(CHDataTypeEnum.DateTime, CHDataTypeEnum.DateTime64), DataTypeEnum.TIMESTAMP),

    STRING(Sets.newHashSet(CHDataTypeEnum.String), DataTypeEnum.STRING),

    BOOLEAN(Sets.newHashSet(CHDataTypeEnum.Bool) ,DataTypeEnum.BOOLEAN)
    ;

    private CHDataType2PythonTypeEnum(Set<CHDataTypeEnum> from, DataTypeEnum to) {
        this.from = from;
        this.to = to;
    }

    private Set<CHDataTypeEnum> from;

    private DataTypeEnum to;

    public Set<CHDataTypeEnum> getFrom() {
        return from;
    }

    public void setFrom(Set<CHDataTypeEnum> from) {
        this.from = from;
    }

    public DataTypeEnum getTo() {
        return to;
    }

    public void setTo(DataTypeEnum to) {
        this.to = to;
    }

    public static CHDataType2PythonTypeEnum ofType(CHDataTypeEnum chDataTypeEnum) {
        for (CHDataType2PythonTypeEnum chDataType2PythonTypeEnum : CHDataType2PythonTypeEnum.values()) {
            if (chDataType2PythonTypeEnum.from.contains(chDataTypeEnum)) {
                return chDataType2PythonTypeEnum;
            }
        }
        throw new UnsupportedOperationException(String.format("clichouse[%s] 无法映射pyspark类型", chDataTypeEnum.name()));
    }
}
