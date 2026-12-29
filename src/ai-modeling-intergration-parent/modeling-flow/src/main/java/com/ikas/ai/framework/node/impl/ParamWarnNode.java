package com.ikas.ai.framework.node.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 参数预警节点
 * @Author: qi.yilai
 * @Date: 2022/8/19 10:35
 * @Version: 1.0.0
 **/
@Slf4j
public class ParamWarnNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String CONTEXT_URL = "/api/algorithm/model/alert";

    private static final String INPUT_VAR = "input_var";
    private static final String ALARM_UPPER_LIMIT = "alarm_upper_limit";
    private static final String ALARM_LOWER_LIMIT = "alarm_lower_limit";
    private static final String BASELINE_TYPE = "baseline_type";
    private static final String ALARM_DIRECTION = "alarm_direction";
    private static final String ALARM_THRESHOLD = "alarm_threshold";

    private static final String DURATION = "duration";
    private static final String MIN_NUMBER_COUNT = "min_number_count";
    private static final String MUTATION_UPPER_LIMIT = "mutation_upper_limit";
    private static final String MUTATION_LOWER_LIMIT = "mutation_lower_limit";
    private static final String MUTATION_MAX_TIME_GAP = "mutation_max_time_gap";
    private static final String FLUCTUATION_UPPER_LIMIT = "fluctuation_upper_limit";
    private static final String FLUCTUATION_TIME_WINDOW = "fluctuation_time_window";
    private static final String FLUCTUATION_MIN_NUMBER_COUNT = "fluctuation_min_number_count";
    private static final String TIME_COLUMN = "time_column";

    private String inputVar;
    private Float alarmUpperLimit;
    private Float alarmLowerLimit;
    private String baselineType;
    private String alarmDirection;
    private Float alarmThreshold;
    private Integer duration;
    private Integer minNumberCount;
    private Float mutationUpperLimit;
    private Float mutationLowerLimit;
    private Integer mutationMaxTimeGap;
    private Float fluctuationUpperLimit;
    private Integer fluctuationTimeWindow;
    private Integer fluctuationMinNumberCount;

    private String timeColumn;

    public ParamWarnNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.PARAM_WARN;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map map = Maps.newHashMap();
        map.put(1L, INPUT_VAR);
        map.put(2L, ALARM_UPPER_LIMIT);
        map.put(3L, ALARM_LOWER_LIMIT);
        map.put(4L, BASELINE_TYPE);
        map.put(5L, ALARM_DIRECTION);
        map.put(6L, ALARM_THRESHOLD);
        map.put(7L, DURATION);
        map.put(8L, MIN_NUMBER_COUNT);
        map.put(9L, MUTATION_UPPER_LIMIT);
        map.put(10L, MUTATION_LOWER_LIMIT);
        map.put(11L, MUTATION_MAX_TIME_GAP);
        map.put(12L, FLUCTUATION_UPPER_LIMIT);
        map.put(13L, FLUCTUATION_TIME_WINDOW);
        map.put(14L, FLUCTUATION_MIN_NUMBER_COUNT);
        map.put(15L, TIME_COLUMN);
        return map;
    }

    @Override
    public void doReady() {
        //N-OP
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.inputVar = configMap.get(INPUT_VAR).getParamValue();
        this.alarmUpperLimit = Float.valueOf(configMap.get(ALARM_UPPER_LIMIT).getParamValue());
        this.alarmLowerLimit = Float.valueOf(configMap.get(ALARM_LOWER_LIMIT).getParamValue());
        this.baselineType = configMap.get(BASELINE_TYPE).getParamValue();
        this.alarmDirection = configMap.get(ALARM_DIRECTION).getParamValue();
        this.alarmThreshold = Float.valueOf(configMap.get(ALARM_THRESHOLD).getParamValue());

        this.duration = Objects.isNull(configMap.get(DURATION).getParamValue()) ? null : Integer.valueOf(configMap.get(DURATION).getParamValue());
        this.minNumberCount = Objects.isNull(configMap.get(MIN_NUMBER_COUNT).getParamValue()) ? null : Integer.valueOf(configMap.get(MIN_NUMBER_COUNT).getParamValue());
        this.mutationUpperLimit = Objects.isNull(configMap.get(MUTATION_UPPER_LIMIT).getParamValue()) ? null : Float.valueOf(configMap.get(MUTATION_UPPER_LIMIT).getParamValue());
        this.mutationLowerLimit = Objects.isNull(configMap.get(MUTATION_LOWER_LIMIT).getParamValue()) ? null : Float.valueOf(configMap.get(MUTATION_LOWER_LIMIT).getParamValue());
        this.mutationMaxTimeGap = Objects.isNull(configMap.get(MUTATION_MAX_TIME_GAP).getParamValue()) ? null : Integer.valueOf(configMap.get(MUTATION_MAX_TIME_GAP).getParamValue());
        this.fluctuationUpperLimit = Objects.isNull(configMap.get(FLUCTUATION_UPPER_LIMIT).getParamValue()) ? null : Float.valueOf(configMap.get(FLUCTUATION_UPPER_LIMIT).getParamValue());
        this.fluctuationTimeWindow = Objects.isNull(configMap.get(FLUCTUATION_TIME_WINDOW).getParamValue()) ? null : Integer.valueOf(configMap.get(FLUCTUATION_TIME_WINDOW).getParamValue());
        this.fluctuationMinNumberCount = Objects.isNull(configMap.get(FLUCTUATION_MIN_NUMBER_COUNT).getParamValue()) ? null : Integer.valueOf(configMap.get(FLUCTUATION_MIN_NUMBER_COUNT).getParamValue());
        this.timeColumn = configMap.get(TIME_COLUMN).getParamValue();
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
        params.put(INPUT_VAR, inputVar);
        params.put(ALARM_UPPER_LIMIT, alarmUpperLimit);
        params.put(ALARM_LOWER_LIMIT, alarmLowerLimit);
        params.put(BASELINE_TYPE, baselineType);
        params.put(ALARM_DIRECTION, alarmDirection);
        params.put(ALARM_THRESHOLD, alarmThreshold);

        params.put(DURATION, duration);
        params.put(MIN_NUMBER_COUNT, minNumberCount);
        params.put(MUTATION_UPPER_LIMIT, mutationUpperLimit);
        params.put(MUTATION_LOWER_LIMIT, mutationLowerLimit);
        params.put(MUTATION_MAX_TIME_GAP, mutationMaxTimeGap);
        params.put(FLUCTUATION_UPPER_LIMIT, fluctuationUpperLimit);
        params.put(FLUCTUATION_TIME_WINDOW, fluctuationTimeWindow);
        params.put(FLUCTUATION_MIN_NUMBER_COUNT, fluctuationMinNumberCount);
        params.put(TIME_COLUMN, timeColumn);
        return params;
    }
}
