package com.ikas.ai.handle;

import com.alibaba.fastjson.serializer.*;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

/**
 * JSON序列，针对fastjson（数据集专用）
 * @ClassName: JsonSerialize
 * @author qi.yilai
 * @version 1.0.0
 */
public class DatasetShowSerializeHandler {

    private static final String DATETIME_FORMAT_TPL = "yyyy-MM-dd HH:mm:ss";
    private static final String DATE_FORMAT_TPL = "yyyy-MM-dd";
    private static final String TIME_FORMAT_TPL = "HH:mm:ss";
    private static final SerializeConfig globalInstance = SerializeConfig.getGlobalInstance();

    static {
        // 配置需要序列的指定类
        globalInstance.put(Double.class, new DoubleSerializerConfig());
        globalInstance.put(Float.class, new FloatSerializerConfig());
        globalInstance.put(Date.class, new SimpleDateFormatSerializer(DATETIME_FORMAT_TPL));
        globalInstance.put(Timestamp.class, new SimpleDateFormatSerializer(DATETIME_FORMAT_TPL));
        globalInstance.put(java.sql.Date.class, new SimpleDateFormatSerializer(DATE_FORMAT_TPL));
        globalInstance.put(java.sql.Time.class, new SimpleDateFormatSerializer(TIME_FORMAT_TPL));
    }

    public static SerializeConfig instance() {
        return globalInstance;
    }

    /**
     * Double格式
     */
    public static class DoubleSerializerConfig extends DoubleSerializer {
        public DoubleSerializerConfig() {}

        @Override
        public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) {
            SerializeWriter out = serializer.out;
            if (object == null) {
                out.writeNull(SerializerFeature.WriteNullNumberAsZero);
                return;
            }
            double doubleValue = (Double) object;
            if (Double.isNaN(doubleValue) || Double.isInfinite(doubleValue)) {
                out.writeNull();
            } else {
                String doubleStr = Double.toString(doubleValue);
                BigDecimal bigDecimal = new BigDecimal(doubleStr);
                out.writeString(bigDecimal.toPlainString());
            }
        }
    }


    public static class FloatSerializerConfig implements ObjectSerializer {

        public FloatSerializerConfig() {}

        @Override
        public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) {
            SerializeWriter out = serializer.out;
            if (object == null) {
                out.writeNull(SerializerFeature.WriteNullNumberAsZero);
                return;
            }
            float floatValue = (Float) object;
            if (Double.isNaN(floatValue) || Float.isInfinite(floatValue)) {
                out.writeNull();
            } else {
                String floatStr = Float.toString(floatValue);
                BigDecimal bigDecimal = new BigDecimal(floatStr);
                out.writeString(bigDecimal.toPlainString());
            }
        }
    }

}