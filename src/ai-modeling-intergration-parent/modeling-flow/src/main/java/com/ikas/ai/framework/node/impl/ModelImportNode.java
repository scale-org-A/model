package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * @Description: 模型导入
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class ModelImportNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/load";

    private static final String MODEL_PATH = "model_path";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    private static final String MODEL_ID = "model_id";

    private String modelPath;
    private String modelPathDir;
    private String modelFilenamePrefix;
    private Long modelId;

    public ModelImportNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.MODEL_IMPORT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, MODEL_PATH);
        map.put(2L, MODEL_PATH_DIR);
        map.put(3L, MODEL_FILENAME_PREFIX);
        map.put(4L, MODEL_ID);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.modelPath = configMap.get(MODEL_PATH).getParamValue();
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
        this.modelId = Long.parseLong(configMap.get(MODEL_ID).getParamValue());
    }

    @Override
    public void doFinish(JSONObject result) {
        //变量设定
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(MODEL_PATH, this.modelPath);
        params.put(MODEL_PATH_DIR, this.modelPathDir);
        params.put(MODEL_FILENAME_PREFIX, this.modelFilenamePrefix);
        return params;
    }
}
