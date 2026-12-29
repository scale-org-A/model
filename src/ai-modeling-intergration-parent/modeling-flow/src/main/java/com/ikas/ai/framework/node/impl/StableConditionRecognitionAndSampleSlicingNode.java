package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/4/3
 * @Description: 稳定工况识别并切片样本
 */
public class StableConditionRecognitionAndSampleSlicingNode extends AbstractAlgorithmNode<JSONObject, JSONObject>{
    private static final String CONTEXT_URL = "/api/algorithm/warn/stable_filter";

    private static final String IN_TAGS = "in_tags";
    private static final String THRESHOLD = "threshold";
    private static final String TIME_DURATION = "time_duration";
    private static final String CONDITION_LIMIT = "condition_limit";
    private static final String FACTOR = "factor";
    private static final String CACHE_ID = "cache_id";

    private String cacheId;
    private String inTags;
    private Integer threshold;
    private Integer timeDuration;
    private Integer conditionLimit;
    private Float factor;

    public StableConditionRecognitionAndSampleSlicingNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.STABLE_CONDITION_RECOGNITION_AND_SAMPLE_SLICING;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        HashMap<Long, String> map = Maps.newHashMap();
        map.put(1L, IN_TAGS);
        map.put(2L, THRESHOLD);
        map.put(3L, TIME_DURATION);
        map.put(4L, CONDITION_LIMIT);
        map.put(5L, FACTOR);
        map.put(6L, CACHE_ID);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.inTags = configMap.get(IN_TAGS).getParamValue();
        this.threshold = Integer.valueOf(configMap.get(THRESHOLD).getParamValue());
        this.timeDuration = Integer.valueOf(configMap.get(TIME_DURATION).getParamValue());
        this.conditionLimit = Integer.valueOf(configMap.get(CONDITION_LIMIT).getParamValue());
        this.factor = Float.valueOf(configMap.get(FACTOR).getParamValue());
        this.cacheId = configMap.get(CACHE_ID).getParamValue();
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
        HashMap<String, Object> map = Maps.newHashMap();
        map.put(IN_TAGS, this.inTags);
        map.put(THRESHOLD, this.threshold);
        map.put(TIME_DURATION, this.timeDuration);
        map.put(CONDITION_LIMIT, this.conditionLimit);
        map.put(FACTOR, this.factor);
        map.put(CACHE_ID,this.cacheId);
        return map;
    }
}