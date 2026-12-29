package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;


public abstract class AbstractTemplateNode extends AbstractAlgorithmNode<JSONObject,JSONObject>{

    /**
     * input params
     */
    protected static final String MODEL_PATH_DIR = "model_path_dir";
    protected static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    protected String modelPathDir;
    protected String modelFilenamePrefix;

    /**
     * usual
     */
    protected static final String SCALER_TYPE = "scaler_type";
    protected static final String HYPER_PARAMS_CONFIG = "hyper_params_config";
    protected Integer scalerType;
    protected JSONObject hyperParamsConfig;

    /**
     * unusual
     */
    protected static final String MAX_DEPTH = "max_depth";
    protected static final String MAX_ITER = "maxIter";
    protected static final String LEARNING_RATE = "learning_rate";
    protected final static String SEED = "seed";
    protected static final String NUM_TREES = "numTrees";
    protected static final String N_ESTIMATORS = "n_estimators";

    protected Integer maxDepth;
    protected Integer maxIter;
    protected Float learningRate;
    protected Integer seed;
    protected Integer numTrees;
    protected Integer nEstimators;

    /**
     * output params
     */
    protected static final String BEST_PARAMS_TABLE_NAME = "best_params_table_name";

    private Map<Long,String> configsMap = Maps.newHashMap();
    private HashSet<Object> declaredNodeFieldsSet;

    public AbstractTemplateNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap, Object... declaredNodeFields) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap, t -> ((AbstractTemplateNode)t).autoFillConfigs(declaredNodeFields));
        declaredNodeFieldsSet = new HashSet<>(Arrays.asList(declaredNodeFields));
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        if (declaredNodeFieldsSet.contains(this.SCALER_TYPE)) {
            this.scalerType = Integer.valueOf(configMap.get(SCALER_TYPE).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.HYPER_PARAMS_CONFIG)){
            this.hyperParamsConfig = JSONObject.parseObject(StringEscapeUtils.unescapeJava(configMap.get(HYPER_PARAMS_CONFIG).getParamValue()));
        }
        if (declaredNodeFieldsSet.contains(this.MODEL_PATH_DIR)&&declaredNodeFieldsSet.contains(this.MODEL_FILENAME_PREFIX)){
            this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
            this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
        }
        if (declaredNodeFieldsSet.contains(this.MAX_DEPTH)){
            this.maxDepth = Integer.valueOf(configMap.get(MAX_DEPTH).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.MAX_ITER)){
            this.maxIter = Integer.valueOf(configMap.get(MAX_ITER).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.LEARNING_RATE)){
            this.learningRate = Float.valueOf(configMap.get(LEARNING_RATE).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.SEED)){
            this.seed = Integer.valueOf(configMap.get(SEED).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.NUM_TREES)){
            this.numTrees = Integer.valueOf(configMap.get(NUM_TREES).getParamValue());
        }
        if (declaredNodeFieldsSet.contains(this.N_ESTIMATORS)){
            this.nEstimators = Integer.valueOf(configMap.get(N_ESTIMATORS).getParamValue());
        }
    }

    private void autoFillConfigs(Object... params){
        HashMap<Long,String> map = Maps.newHashMap();
        for (Object param: params) {
            String paramString = (String) param;
            map.put(quickL(map),paramString);
        }
        this.configsMap = map;
    }

    private Long quickL(Map map){
        return Long.valueOf(map.keySet().size() + 1);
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
    public Map<Long, String> nodeConfigs() {
        return configsMap;
    }

    @Override
    public Map<String, Object> params() {
        Map paramsMap = Maps.newHashMap();

        if (declaredNodeFieldsSet.contains(this.SCALER_TYPE)) {
            paramsMap.put(SCALER_TYPE,this.scalerType);
        }
        if (declaredNodeFieldsSet.contains(this.HYPER_PARAMS_CONFIG)){
            paramsMap.put(HYPER_PARAMS_CONFIG,this.hyperParamsConfig);
        }
        if (declaredNodeFieldsSet.contains(this.MODEL_PATH_DIR)&&declaredNodeFieldsSet.contains(this.MODEL_FILENAME_PREFIX)){
            paramsMap.put(MODEL_PATH_DIR,modelPathDir);
            paramsMap.put(MODEL_FILENAME_PREFIX,modelFilenamePrefix);
        }
        if (declaredNodeFieldsSet.contains(this.MAX_DEPTH)){
            paramsMap.put(MAX_DEPTH, this.maxDepth);
        }
        if (declaredNodeFieldsSet.contains(this.MAX_ITER)){
            paramsMap.put(MAX_ITER, this.maxIter);
        }
        if (declaredNodeFieldsSet.contains(this.LEARNING_RATE)){
            paramsMap.put(LEARNING_RATE, this.learningRate);
        }
        if (declaredNodeFieldsSet.contains(this.SEED)){
            paramsMap.put(SEED, this.seed);
        }
        if (declaredNodeFieldsSet.contains(this.NUM_TREES)){
            paramsMap.put(NUM_TREES, this.numTrees);
        }
        if (declaredNodeFieldsSet.contains(this.N_ESTIMATORS)){
            paramsMap.put(N_ESTIMATORS, this.nEstimators);
        }
        return paramsMap;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void doFinish(JSONObject result) {

    }

}
