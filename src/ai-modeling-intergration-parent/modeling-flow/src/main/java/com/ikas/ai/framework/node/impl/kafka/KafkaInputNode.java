package com.ikas.ai.framework.node.impl.kafka;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: kafka输入
 * @Author: qi.yilai
 * @Date: 2022/10/31 14:15
 * @Version: 1.0.0
 **/
public class KafkaInputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/kafka/input";

    private static final String KAFKA_HOST = "kafka_host";
    private static final String KAFKA_TOPIC = "kafka_topic";
    private static final String KAFKA_GROUP = "kafka_group";
    private static final String READ_TYPE = "read_type";
    private static final String PARTION_NUMBER = "partion_number";
    private static final String PARTION_OFFSET = "partion_offset";
    private static final String TIMESTAMP_OFFSET = "timestamp_offset";
    private static final String KAFKA_POLL_TYPE = "kafka_poll_type";
    private static final String DATA_MODE = "data_mode";
    private static final String KAFKA_CONNECT_TIMEOUT = "kafka_connect_timeout";
    private static final String COLUMN_TYPE = "column_types";
    private static final String BATCH_TYPE = "batch_type";
    private static final String BATCH_TYPE_VALUE = "batch_type_value";

    private List<String> kafkaHost;
    private String kafkaTopic;
    private String kafkaGroup;
    private Integer readType;
    private Integer partionNumber;
    private Integer partionOffset;
    private String timestampOffset;
    private Integer kafkaPollType;
    private Integer dataMode;
    private long kafkaConnectTimeout;
    private String columnType;
    private Byte batchType;
    private Long batchTypeValue;

    public KafkaInputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.KAFKA_INPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, KAFKA_HOST);
        map.put(2L, KAFKA_TOPIC);
        map.put(3L, KAFKA_GROUP);
        map.put(4l, READ_TYPE);
        map.put(5l, PARTION_NUMBER);
        map.put(6l, PARTION_OFFSET);
        map.put(7l, TIMESTAMP_OFFSET);
        map.put(8l, KAFKA_POLL_TYPE);
        map.put(9l, KAFKA_CONNECT_TIMEOUT);
        map.put(10l, COLUMN_TYPE);
        map.put(11l, DATA_MODE);
        map.put(12L, BATCH_TYPE);
        map.put(13L, BATCH_TYPE_VALUE);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.kafkaHost = Arrays.asList(StringUtils.split(configMap.get(KAFKA_HOST).getParamValue(), ","));
        this.kafkaTopic = configMap.get(KAFKA_TOPIC).getParamValue();
        this.kafkaGroup = configMap.get(KAFKA_GROUP).getParamValue();
        this.readType = Integer.parseInt(configMap.get(READ_TYPE).getParamValue());
        this.partionNumber = StringUtils.isNotEmpty(configMap.get(PARTION_NUMBER).getParamValue()) ? Integer.parseInt(configMap.get(PARTION_NUMBER).getParamValue()) : null;
        this.partionOffset = StringUtils.isNotEmpty(configMap.get(PARTION_OFFSET).getParamValue()) ? Integer.parseInt(configMap.get(PARTION_OFFSET).getParamValue()) : null;
        this.timestampOffset = StringUtils.isNotEmpty(configMap.get(TIMESTAMP_OFFSET).getParamValue()) ? configMap.get(TIMESTAMP_OFFSET).getParamValue() : null;
        this.kafkaPollType = Integer.parseInt(configMap.get(KAFKA_POLL_TYPE).getParamValue());
        this.dataMode = Integer.parseInt(configMap.get(DATA_MODE).getParamValue());
        this.kafkaConnectTimeout = Long.parseLong(configMap.get(KAFKA_CONNECT_TIMEOUT).getParamValue());
        this.columnType = configMap.get(COLUMN_TYPE).getParamValue();
        this.batchType = StringUtils.isNotEmpty(configMap.get(BATCH_TYPE).getParamValue()) ? Byte.parseByte(configMap.get(BATCH_TYPE).getParamValue()) : null;
        this.batchTypeValue = StringUtils.isNotEmpty(configMap.get(BATCH_TYPE_VALUE).getParamValue()) ? Long.parseLong(configMap.get(BATCH_TYPE_VALUE).getParamValue()) : null;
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
        params.put(KAFKA_GROUP, kafkaGroup);
        params.put(READ_TYPE, readType);
        params.put(PARTION_NUMBER, partionNumber);
        params.put(PARTION_OFFSET, partionOffset);
        params.put(TIMESTAMP_OFFSET, timestampOffset);
        params.put(KAFKA_POLL_TYPE, kafkaPollType);
        params.put(DATA_MODE, dataMode);
        params.put(KAFKA_CONNECT_TIMEOUT, kafkaConnectTimeout);
        params.put(COLUMN_TYPE, columnType);
        params.put(BATCH_TYPE, batchType);
        params.put(BATCH_TYPE_VALUE, batchTypeValue);
        return params;
    }
}
