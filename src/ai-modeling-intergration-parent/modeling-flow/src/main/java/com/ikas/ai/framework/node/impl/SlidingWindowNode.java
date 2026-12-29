package com.ikas.ai.framework.node.impl;


import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/3/5
 * @Description: 滑动窗口
 */
public class SlidingWindowNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/sliding_window";
    //随机种子
    private static final String CACHE_ID = "cache_id";
    //窗宽
    private static final String WINDOW_WIDTH = "window_width";

    private String cacheId;
    private Integer windowWidth;

    public SlidingWindowNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.SLIDING_WINDOW;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, CACHE_ID);
        map.put(2L, WINDOW_WIDTH);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.cacheId = configMap.get(CACHE_ID).getParamValue();
        this.windowWidth = Integer.valueOf(configMap.get(WINDOW_WIDTH).getParamValue());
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
        map.put(CACHE_ID, this.cacheId);
        map.put(WINDOW_WIDTH, this.windowWidth);
        return map;
    }
}