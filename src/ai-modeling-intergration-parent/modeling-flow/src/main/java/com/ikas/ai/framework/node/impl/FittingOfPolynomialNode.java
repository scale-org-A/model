package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * @Description: 多项式拟合节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class FittingOfPolynomialNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/polynomial";

    private static final String DEGREE = "degree";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    private static final String SCALER_TYPE = "scaler_type";
    private static final String MAX_ITER = "maxIter";
    private static final String ELASTIC_NET_PARAM = "elasticNetParam";
    private static final String REG_PARAM = "regParam";
    private static final String HYPER_PARAMS_CONFIG = "hyper_params_config";

    private Integer degree;
    private String modelPathDir;
    private String modelFilenamePrefix;
    private Integer scalerType;
    private Integer maxIter;
    private Float elasticNetParam;
    private Float regParam;
    private JSONObject hyperParamsConfig;

    public FittingOfPolynomialNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.FITTING_OF_POLYNOMIAL;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, DEGREE);
        map.put(2L, MODEL_PATH_DIR);
        map.put(3L, MODEL_FILENAME_PREFIX);
        map.put(4L, SCALER_TYPE);
        map.put(5L, MAX_ITER);
        map.put(6L, ELASTIC_NET_PARAM);
        map.put(7L, REG_PARAM);
        map.put(8L, HYPER_PARAMS_CONFIG);

        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.degree = Integer.valueOf(configMap.get(DEGREE).getParamValue());
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
        this.scalerType = Integer.parseInt(configMap.get(SCALER_TYPE).getParamValue());
        this.maxIter = Integer.valueOf(configMap.get(MAX_ITER).getParamValue());
        this.elasticNetParam = Float.valueOf(configMap.get(ELASTIC_NET_PARAM).getParamValue());
        this.regParam = Float.valueOf(configMap.get(REG_PARAM).getParamValue());
        this.hyperParamsConfig = JSONObject.parseObject(configMap.get(HYPER_PARAMS_CONFIG).getParamValue());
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
        params.put(DEGREE, degree);
        params.put(MODEL_PATH_DIR, modelPathDir);
        params.put(MODEL_FILENAME_PREFIX, modelFilenamePrefix);
        params.put(SCALER_TYPE, scalerType);
        params.put(MAX_ITER, maxIter);
        params.put(ELASTIC_NET_PARAM, elasticNetParam);
        params.put(REG_PARAM, regParam);
        params.put(HYPER_PARAMS_CONFIG, hyperParamsConfig);
        return params;
    }
}
