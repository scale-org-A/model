package com.ikas.ai.framework.util;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.FlowDirection;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * @Description: 流程方向工具类
 * @Author: qi.yilai
 * @Date: 2023/8/15 14:00
 * @Version: 1.0.0
 **/
@Slf4j
public class FlowDirectionUtils {
    protected static final String TABLE_NAME = "table_name";
    protected static final String DATA_FRAME_NAME = "data_frame_name";
    protected static final String MODEL_PATH = "model_path";
    protected static final String R = "r";
    private static final String INPUT_PARAMS = "input_params";
    private static final String TABLE_NAME_FORMAT = "df%d_table_name";
    private static final String DATA_FRAME_NAME_FORMAT = "df%d_data_frame_name";
    private static final String MODEL_FORMAT = "m%d";
    private static final String RESULT_FORMAT = "r%d";
    private static final String DF_PREFIX = "df";
    private static final String OUTPUT_DF_PREFIX = "OUTPUT_D";

    /**
     *  key -> value
     *
     *  OUTPUT_D1 - df1_table_name
     *  OUTPUT_D2 - df2_table_name
     *          .
     *          .
     *          .
     *   OUTPUT_D100 - df100_table_name
     */
    private static final Map<FlowDirection, String> direction2OutputTableNameMap = Maps.newHashMap();
    /**
     *  key -> value
     *
     *  OUTPUT_D1 - df1_data_frame_name
     *  OUTPUT_D2 - df2_data_frame_name
     *          .
     *          .
     *          .
     *   OUTPUT_D100 - df100_data_frame_name
     */
    private static final Map<FlowDirection, String> direction2OutputDataFrameNameMap = Maps.newHashMap();
    /**
     *  key -> value
     *
     *  OUTPUT_M1 - m1
     *  OUTPUT_M2 - m2
     *          .
     *          .
     *          .
     *   OUTPUT_M100 - m100
     */
    private static final Map<FlowDirection, String> direction2OutModelNameMap = Maps.newHashMap();

    /**
     *  key -> value
     *
     *  OUTPUT_R1 - r1
     *  OUTPUT_R2 - r2
     *          .
     *          .
     *          .
     *   OUTPUT_R100 - r100
     */
    private static final Map<FlowDirection, String> direction2OutResultNameMap = Maps.newHashMap();

    /**
     *  key -> value
     *
     *  INPUT_D1 - df1_table_name
     *  INPUT_D2 - df2_table_name
     *          .
     *          .
     *          .
     *   INPUT_D100 - df100_table_name
     */
    private static final Map<FlowDirection, String> direction2InputTableNameMap = Maps.newHashMap();

    /**
     *  key -> value
     *
     *  INPUT_D1 - df1_data_frame_name
     *  INPUT_D2 - df2_data_frame_name
     *          .
     *          .
     *          .
     *   INPUT_D100 - df100_data_frame_name
     */
    private static final Map<FlowDirection, String> direction2InputDataFrameNameMap = Maps.newHashMap();

    /**
     *  key -> value
     *
     *  INPUT_M1 - m1
     *  INPUT_M2 - m2
     *          .
     *          .
     *          .
     *   INPUT_M100 - m100
     */
    private static final Map<FlowDirection, String> direction2InputModelNameMap = Maps.newHashMap();

    /**
     *  key -> value
     *
     *  INPUT_R1 - r1
     *  INPUT_R2 - r2
     *          .
     *          .
     *          .
     *   INPUT_R100 - r100
     */
    private static final Map<FlowDirection, String> direction2InputResultNameMap = Maps.newHashMap();

    static {
        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("OUTPUT_D" + i);
            String value = String.format(TABLE_NAME_FORMAT, i);
            direction2OutputTableNameMap.put(key, value);
        }
        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("OUTPUT_D" + i);
            String value = String.format(DATA_FRAME_NAME_FORMAT, i);
            direction2OutputDataFrameNameMap.put(key, value);
        }
        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("OUTPUT_M" + i);
            String value = String.format(MODEL_FORMAT, i);
            direction2OutModelNameMap.put(key, value);
        }

        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("OUTPUT_R" + i);
            String value = String.format(RESULT_FORMAT, i);
            direction2OutResultNameMap.put(key, value);
        }

        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("INPUT_D" + i);
            String value = String.format(TABLE_NAME_FORMAT, i);
            direction2InputTableNameMap.put(key, value);
        }
        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("INPUT_D" + i);
            String value = String.format(DATA_FRAME_NAME_FORMAT, i);
            direction2InputDataFrameNameMap.put(key, value);
        }

        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("INPUT_M" + i);
            String value = String.format(MODEL_FORMAT, i);
            direction2InputModelNameMap.put(key, value);
        }

        for (int i = 1; i <= 100; i++) {
            FlowDirection key = FlowDirection.valueOf("INPUT_R" + i);
            String value = String.format(RESULT_FORMAT, i);
            direction2InputResultNameMap.put(key, value);
        }
    }

    /**
     * 处理输出FlowDirection
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    public static void handlerOutputForD(FlowDirection outFlowDirection, JSONObject jsonObject) {
        String tableNameKey = direction2OutputTableNameMap.get(outFlowDirection);
        String dataframeNameKey = direction2OutputDataFrameNameMap.get(outFlowDirection);

        String tableName = jsonObject.getString(tableNameKey);
        String dataFrameName = jsonObject.getString(dataframeNameKey);


        for (int i = 1; i <= 100 ;i++) {
            String tmpTableKey = String.format(TABLE_NAME_FORMAT, i);
            String tmpDataFrameKey = String.format(DATA_FRAME_NAME_FORMAT, i);
            jsonObject.remove(tmpTableKey);
            jsonObject.remove(tmpDataFrameKey);
        }

        jsonObject.put(TABLE_NAME, tableName);
        jsonObject.put(DATA_FRAME_NAME, dataFrameName);
    }

    /**
     * 处理输出FlowDirection
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    public static void handlerOutputForM(FlowDirection outFlowDirection, JSONObject jsonObject) {
        String modelKey = direction2OutModelNameMap.get(outFlowDirection);
        String modelPath = jsonObject.getString(modelKey);

        jsonObject.put(MODEL_PATH, modelPath);
        for (int i = 1; i <= 100 ;i++) {
            String tmpKey = String.format(MODEL_FORMAT, i);
            jsonObject.remove(tmpKey);
        }
    }

    /**
     * 处理输出FlowDirection
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    public static void handlerOutputForR(FlowDirection outFlowDirection, JSONObject jsonObject) {
        String resultKey = direction2OutResultNameMap.get(outFlowDirection);
        Boolean r = jsonObject.getBoolean(resultKey);

        jsonObject.put(R, r);
        for (int i = 1; i <= 100 ;i++) {
            String tmpKey = String.format(RESULT_FORMAT, i);
            jsonObject.remove(tmpKey);
        }
    }

    /**
     * 处理输入FlowDirection
     *
     * @param inFlowDirection
     * @param jsonObject
     * @param tableName
     * @param dataFrameName
     */
    public static void handlerInputForD(FlowDirection inFlowDirection, JSONObject jsonObject, String tableName, String dataFrameName) {
        String tableKey = direction2InputTableNameMap.get(inFlowDirection);
        String dataframeKey = direction2InputDataFrameNameMap.get(inFlowDirection);

        JSONObject inputParams = new JSONObject();
        inputParams.put(tableKey, tableName);
        inputParams.put(dataframeKey, dataFrameName);
        jsonObject.put(INPUT_PARAMS, inputParams);
    }

    /**
     * 处理输入FlowDirection
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    public static void handlerInputForM(FlowDirection inFlowDirection, JSONObject jsonObject, String modelPath) {
        String modelKey = direction2InputModelNameMap.get(inFlowDirection);
        JSONObject inputParams = new JSONObject();

        inputParams.put(modelKey, modelPath);
        jsonObject.put(INPUT_PARAMS, inputParams);
    }

    /**
     * 处理输入FlowDirection
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    public static void handlerInputForR(FlowDirection inFlowDirection, JSONObject jsonObject, Boolean r) {
        String resultKey = direction2InputResultNameMap.get(inFlowDirection);
        JSONObject inputParams = new JSONObject();

        inputParams.put(resultKey, r);
        jsonObject.put(INPUT_PARAMS, inputParams);
    }

    /**
     *  df1 -> OUTPUT_D1
     *  df2 -> OUTPUT_D2
     *
     * @param dfName
     * @return
     */
    public static FlowDirection convertOutputForD(String dfName) {
        if (dfName.equals(DF_PREFIX)) {
            return FlowDirection.DATA;
        } else {
            int outputDIndex = dfName.indexOf(DF_PREFIX);
            if (outputDIndex < 0) {
                return null;
            }
            String number = dfName.substring(outputDIndex + DF_PREFIX.length());
            return FlowDirection.of(OUTPUT_DF_PREFIX + number);
        }
    }

    public static void main(String[] args) {
        log.info("direction2OutputTableNameMap:{}", JSONObject.toJSONString(direction2OutputTableNameMap));
        log.info("direction2OutputDataFrameNameMap:{}", JSONObject.toJSONString(direction2OutputDataFrameNameMap));
        log.info("direction2OutModelNameMap:{}", JSONObject.toJSONString(direction2OutModelNameMap));

        log.info("direction2InputTableNameMap:{}", JSONObject.toJSONString(direction2InputTableNameMap));
        log.info("direction2InputDataFrameNameMap:{}", JSONObject.toJSONString(direction2InputDataFrameNameMap));
        log.info("direction2InputModelNameMap:{}", JSONObject.toJSONString(direction2InputModelNameMap));

        log.info("direction2InputResultNameMap:{}", JSONObject.toJSONString(direction2InputResultNameMap));

        log.info(convertOutputForD("df5").name());
    }
}
