package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 相关系数特征筛选节点(敏感性分析)
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
public class CorrelationCoefficientFeatureExtractionNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/data/corr";
    private static final String CORR_TABLE_NAME = "corr_table_name";

    private static final String SELECT_VARIABLES = "select_variables";
    private static final String THRESHOLD = "threshold";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";

    private List<String> selectVariables;
    private Float threshold;
    private String modelPathDir;
    private String modelFilenamePrefix;

    public CorrelationCoefficientFeatureExtractionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.CORRELATION_COEFFICIENT_FEATURE_EXTRACTION;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, SELECT_VARIABLES);
        map.put(2L, THRESHOLD);
        map.put(3L, MODEL_PATH_DIR);
        map.put(4L, MODEL_FILENAME_PREFIX);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.selectVariables = Arrays.asList(StringUtils.split(configMap.get(SELECT_VARIABLES).getParamValue(), ","));
        this.threshold = Float.valueOf(configMap.get(THRESHOLD).getParamValue());
        this.modelPathDir = configMap.get(MODEL_PATH_DIR).getParamValue();
        this.modelFilenamePrefix = configMap.get(MODEL_FILENAME_PREFIX).getParamValue();
    }

    @Override
    public void doFinish(JSONObject result) {
        //变量设定
    }

    @Override
    public Collection<String> resultCollections() {
        List<String> collections = Lists.newArrayList();
        String tableName = result.getString(TABLE_NAME);
        String corrTable = result.getString(CORR_TABLE_NAME);
        if (StringUtils.isNotEmpty(tableName)) {
            collections.add(tableName);
        }
        if (StringUtils.isNotEmpty(corrTable)) {
            collections.add(corrTable);
        }
        return collections;
    }

    @Override
    public String contextUrl() {
        return CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> params = Maps.newHashMap();
        params.put(SELECT_VARIABLES, selectVariables);
        params.put(THRESHOLD, threshold);
        params.put(MODEL_PATH_DIR, modelPathDir);
        params.put(MODEL_FILENAME_PREFIX, modelFilenamePrefix);
        return params;
    }
}
