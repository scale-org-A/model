package com.ikas.ai.framework.node.impl.smartWarn;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.List;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2024/3/5
 * @Description: 计时器
 */
public class TimerNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/warn/vbm_timer_predict";

    private static final String IN_TAGS = "in_tags";
    private static final String ACCUMULATOR = "accumulator";

    private List<String> inTags;
    private Integer accumulator;

    public TimerNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.TIMER;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, IN_TAGS);
        map.put(2L, ACCUMULATOR);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.inTags = JSON.parseArray(configMap.get(IN_TAGS).getParamValue()).toJavaList(String.class);
        this.accumulator = Integer.valueOf(configMap.get(ACCUMULATOR).getParamValue());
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
        map.put(IN_TAGS, this.inTags);
        map.put(ACCUMULATOR, this.accumulator);
        return map;
    }
}