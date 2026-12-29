package com.ikas.ai.framework.node.impl.kafka;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.Cache;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: kafka输出
 * @Author: qi.yilai
 * @Date: 2022/10/31 17:45
 * @Version: 1.0.0
 **/
public class KafkaOutputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/kafka/output";

    private static final String KAFKA_HOST = "kafka_host";
    private static final String KAFKA_TOPIC = "kafka_topic";
    private static final String COLUMN_TYPE = "column_types";
    private static final String OUTPUT_TYPE = "output_type";

    private List<String> kafkaHost;
    private String kafkaTopic;
    private String columnType;
    private Integer outputType;

    public KafkaOutputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.KAFKA_OUTPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, KAFKA_HOST);
        map.put(2L, KAFKA_TOPIC);
        map.put(3l, COLUMN_TYPE);
        map.put(4l, OUTPUT_TYPE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.kafkaHost = Arrays.asList(StringUtils.split(configMap.get(KAFKA_HOST).getParamValue(), ","));
        this.kafkaTopic = configMap.get(KAFKA_TOPIC).getParamValue();
        this.columnType = configMap.get(COLUMN_TYPE).getParamValue();
        this.outputType = Integer.parseInt(configMap.get(OUTPUT_TYPE).getParamValue());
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
        Map<String, Object> params = Maps.newHashMap();
        params.put(KAFKA_HOST, kafkaHost);
        params.put(KAFKA_TOPIC, kafkaTopic);
        params.put(COLUMN_TYPE, columnType);
        params.put(OUTPUT_TYPE, outputType);
        return params;
    }

    @Override
    public void checkCache() {
        if (cache() != Cache.NOT_SUPPORTED.getCode()) {
            throw new UnsupportedOperationException("kafka输入不支持缓存操作，请检查配置");
        }
    }
}
