package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 随机森林回归
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class RandomForestRegressionNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/random_forest_regress";

    private static final String NUMTREES = "numTrees";
    private static final String MAXDEPTH = "maxDepth";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    private static final String SCALER_TYPE = "scaler_type";
    private static final String FEATURE_SUBSET_STRATEGY = "feature_subset_strategy";
    private static final String SEED = "seed";
    private static final String HYPER_PARAMS_CONFIG = "hyper_params_config";
    private static final String BEST_PARAMS_TABLE_NAME = "best_params_table_name";


    private Integer numTrees;
    private Integer maxDepth;
    private String modelPathDir;
    private String modelFilenamePrefix;
    private Integer scalerType;
    private String featureSubsetStrategy;
    private Integer seed;
    private JSONObject hyperParamsConfig;


    public RandomForestRegressionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.RANDOM_FOREST_REGRESSION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, NUMTREES);
        map.put(2L, MAXDEPTH);
        map.put(3L, MODEL_PATH_DIR);
        map.put(4L, MODEL_FILENAME_PREFIX);
        map.put(5L, SCALER_TYPE);
        map.put(6L, FEATURE_SUBSET_STRATEGY);
        map.put(7L, SEED);
        map.put(8L, HYPER_PARAMS_CONFIG);
        return map;
    }

    @Override
    public Collection<String> resultCollections() {
        List<String> collections = Lists.newArrayList();
        String tableName = result.getString(TABLE_NAME);
        String bestTableName = result.getString(BEST_PARAMS_TABLE_NAME);
        if (StringUtils.isNotEmpty(tableName)) {
            collections.add(tableName);
        }
        if (StringUtils.isNotEmpty(bestTableName)) {
            collections.add(bestTableName);
        }
        return collections;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.numTrees = Integer.valueOf(configMap.get(NUMTREES).getParamValue());
        this.maxDepth = Integer.valueOf(configMap.get(MAXDEPTH).getParamValue());
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
        this.scalerType = Integer.parseInt(configMap.get(SCALER_TYPE).getParamValue());
        this.featureSubsetStrategy = configMap.get(FEATURE_SUBSET_STRATEGY).getParamValue();
        this.hyperParamsConfig = JSON.parseObject(configMap.get(HYPER_PARAMS_CONFIG).getParamValue());
        this.seed = Integer.parseInt(configMap.get(SEED).getParamValue());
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
        params.put(NUMTREES, this.numTrees);
        params.put(MAXDEPTH, this.maxDepth);
        params.put(MODEL_PATH_DIR, this.modelPathDir);
        params.put(MODEL_FILENAME_PREFIX, this.modelFilenamePrefix);
        params.put(SCALER_TYPE, this.scalerType);
        params.put(FEATURE_SUBSET_STRATEGY, this.featureSubsetStrategy);
        params.put(SEED, this.seed);
        params.put(HYPER_PARAMS_CONFIG, this.hyperParamsConfig);
        return params;
    }
}
