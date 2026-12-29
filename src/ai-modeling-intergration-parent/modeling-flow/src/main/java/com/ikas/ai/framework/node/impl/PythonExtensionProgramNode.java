package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.util.FlowDirectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: python扩展编程
 * @Author: qi.yilai
 * @Date: 2022/12/7 14:58
 * @Version: 1.0.0
 **/
public class PythonExtensionProgramNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String OUTPUT_PARAMS = "output_params";
    private static final String INPUT_PARAMS = "input_params";
    private static final String PARAMS = "params";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String CALC_TYPE = "calc_type";

    private static final String CONTEXT_URL = "/api/algorithm/script/execute";
    private static final String SCRIPT_STR = "script_str";
    private static final String TABLE_NAME_FORMAT = "df%d_table_name";

    private String[] outputParams;
    private String scriptStr;
    private JSONObject params;
    private String modelPathDir;
    private String calcType;

    public PythonExtensionProgramNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.PYTHON_EXTENSION_PROGRAM;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> nodeMap = Maps.newHashMap();
        nodeMap.put(1l, OUTPUT_PARAMS);
        nodeMap.put(2l, SCRIPT_STR);
        nodeMap.put(3l, PARAMS);
        nodeMap.put(4L, MODEL_PATH_DIR);
        nodeMap.put(5l, CALC_TYPE);
        return nodeMap;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.outputParams = StringUtils.split(configMap.get(OUTPUT_PARAMS).getParamValue(), ",");
        this.scriptStr = configMap.get(SCRIPT_STR).getParamValue();
        this.params = StringUtils.isNotEmpty(configMap.get(PARAMS).getParamValue()) ? JSONObject.parseObject(configMap.get(PARAMS).getParamValue()) : new JSONObject();
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.calcType = configMap.get(CALC_TYPE).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    /**
     * python扩展编程输出2种数据类型
     * 1 ：DF1 ~ DF100 最多100个数据集输出 -》 转换成 table_name 、data_frame_name 作为下一个算法的输入
     * 2 ：M1 ~ M100 最多100个模型输出 -》 转换成 model_path 作为下一个算法的输入
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerOutFlowDirection(FlowDirection outFlowDirection, JSONObject jsonObject) {
        if (FlowDirection.isOutputDEnum(outFlowDirection)) {
            FlowDirectionUtils.handlerOutputForD(outFlowDirection, jsonObject);
        } else if (FlowDirection.isOutputMEnum(outFlowDirection)) {
            FlowDirectionUtils.handlerOutputForM(outFlowDirection, jsonObject);
        }
    }

    /**
     *  python扩展编程有2中类型参数
     *  1：DF1 ~ DF100 最多100个数据集作为入参
     *  2：M1 ~ M100 最多100个模型作为入参
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        String tableName = (String)jsonObject.remove(TABLE_NAME);
        String dataFrameName = (String)jsonObject.remove(DATA_FRAME_NAME);
        String modelPath = (String)jsonObject.remove(MODEL_PATH);

        // python扩展编程输入数据集
        if (FlowDirection.isInputDEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForD(inFlowDirection, jsonObject, tableName, dataFrameName);
        } else if (FlowDirection.isInputMEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForM(inFlowDirection, jsonObject, modelPath);
        }
    }

    @Override
    public Collection<String> resultCollections() {
        if (Objects.isNull(result)) {
            return Lists.newArrayList();
        }
        if (result instanceof JSONObject) {
            List<String> collections = Lists.newArrayList();
            for (int i = 1; i <= 100; i++) {
                String tableNameKey = String.format(TABLE_NAME_FORMAT, i);
                if (result.containsKey(tableNameKey)) {
                    collections.add(result.getString(tableNameKey));
                }
            }
           return collections;
        }
        return Lists.newArrayList();
    }

    @Override
    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);;
        } else {
            JSONObject oldInputParams = (JSONObject) previousResult.remove(INPUT_PARAMS);
            if (Objects.isNull(oldInputParams)) {
                oldInputParams = new JSONObject();
            }
            JSONObject newInputParams = (JSONObject) result.remove(INPUT_PARAMS);
            if (Objects.nonNull(newInputParams)) {
                oldInputParams.putAll(newInputParams);
            }

            previousResult = converter.concat(previousResult, result);
            previousResult.put(INPUT_PARAMS, oldInputParams);
        }
        removeUselessProperties();
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(OUTPUT_PARAMS, this.outputParams);
        params.put(SCRIPT_STR, this.scriptStr);
        params.put(PARAMS, this.params);
        params.put(MODEL_PATH_DIR, this.modelPathDir);
        params.put(CALC_TYPE, this.calcType);
        return params;
    }
}
