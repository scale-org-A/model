package com.ikas.ai.server.common.column;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.model.base.KeyValue;
import com.ikas.ai.enums.DataTypeEnum;
import com.ikas.ai.enums.Pattern;

import java.util.List;
import java.util.Objects;

/**
 * @Description: 解析字符串
 * @Author: qi.yilai
 * @Date: 2022/11/3 17:21
 * @Version: 1.0.0
 **/
public class ColumnTypeUtil {

    /**
     * 解析 json字符串， 获取
     *
     * @param jsonString
     * @return
     */
    public static List<ColumnType> parseJSONString(String jsonString) {
        JSONObject jsonObject = JSON.parseObject(jsonString);
        List<ColumnType> types = Lists.newArrayList();

        for (String key : jsonObject.keySet()) {
            if (Objects.isNull(jsonObject.get(key))) {
                continue;
            }
            String value = jsonObject.get(key).toString();

            ColumnType columnType = new ColumnType();
            columnType.setColumnName(key);
            BinaryTuple<String, Pattern> tuple = getType(value);
            columnType.setType(tuple.getData1());
            columnType.setPattern(Objects.nonNull(tuple.getData2()) ? tuple.getData2().getPattern() : null);

            types.add(columnType);
        }
        return types;
    }

    /**
     * 根据字符串解析出对应的类型
     *
     * @param value
     * @return
     */
    public static BinaryTuple<String, Pattern> getType(String value) {
        DataTypeEnum[] dataTypeEnums = DataTypeEnum.values();
        for (DataTypeEnum dt : dataTypeEnums) {
            if (dt.valid(value)) {
                return BinaryTuple.of(dt.getCode(), dt.findPattern(value));
            }
        }
        return BinaryTuple.of(DataTypeEnum.NONE.getCode(), null);
    }

    /**
     * 根据字符串解析出对应的类型
     *
     * @param value
     * @return
     */
    public static DataTypeEnum parseType(String value) {
        DataTypeEnum[] dataTypeEnums = DataTypeEnum.values();
        for (DataTypeEnum dt : dataTypeEnums) {
            if (dt.valid(value)) {
                return dt;
            }
        }
        return null;
    }

    public static KeyValue parseValue(String value) {
        DataTypeEnum[] dataTypeEnums = DataTypeEnum.values();
        for (DataTypeEnum dt : dataTypeEnums) {
            if (dt.valid(value)) {
                Pattern pattern = null;
                if (dt == DataTypeEnum.DATE || dt == DataTypeEnum.TIMESTAMP) {
                    pattern = dt.findPattern(value);
                }
                return KeyValue.of(null != pattern ? pattern.getPattern() : null, dt.convert(value));
            }
        }
        return KeyValue.empty();
    }
}
