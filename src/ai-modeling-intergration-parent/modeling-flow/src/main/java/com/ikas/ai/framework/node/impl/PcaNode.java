package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: pca算法
 * @Author: qi.yilai
 * @Date: 2023/2/10 19:05
 * @Version: 1.0.0
 **/
public class PcaNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/pca";

    private static final String SELECT_VARIABLE = "select_variables";
    private static final String SCALER_TYPE = "scaler_type";
    private static final String FEATURE_NUMS = "feature_nums";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";

    private List<String> selectVariables;
    private Integer scalerType;
    private Integer featureNums;
    private String modelPathDir;
    private String modelFilenamePrefix;

    @Override
    public NodeType type() {
        return NodeType.PCA;
    }

    public PcaNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, SELECT_VARIABLE);
        map.put(2l, SCALER_TYPE);
        map.put(3l, FEATURE_NUMS);
        map.put(4l, MODEL_PATH_DIR);
        map.put(5l, MODEL_FILENAME_PREFIX);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectVariables = Arrays.asList(StringUtils.split(configMap.get(SELECT_VARIABLE).getParamValue(), ","));
        this.scalerType = Integer.parseInt(configMap.get(SCALER_TYPE).getParamValue());
        this.featureNums = Integer.parseInt(configMap.get(FEATURE_NUMS).getParamValue());
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {

    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> map = Maps.newHashMap();
        map.put(SELECT_VARIABLE, this.selectVariables);
        map.put(SCALER_TYPE, this.scalerType);
        map.put(FEATURE_NUMS, this.featureNums);
        map.put(MODEL_PATH_DIR, this.modelPathDir);
        map.put(MODEL_FILENAME_PREFIX, this.modelFilenamePrefix);
        return map;
    }
}
