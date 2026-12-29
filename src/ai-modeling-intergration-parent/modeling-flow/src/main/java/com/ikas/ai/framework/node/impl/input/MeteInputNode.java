package com.ikas.ai.framework.node.impl.input;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;

import java.util.Map;

/**
 * 测点输入组件
 * @author dbh
 */
public class MeteInputNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String CONTEXT_URL = "/api/algorithm/data/mete_input";

    //测点集合信息
    private static final String CONFIG = "config";
    //时间区间集合
    private static final String TIME_RANGES = "time_ranges";
    //是否获取当前时间的最新一条数据
    private static final String IS_LATEST = "is_latest";
    //追溯N天前的数据，N<=15。（若时间区间有记录，则追溯时刻为最晚结束时间；否则为当前时间-N天）
    private static final String PREVIOUS_N_DAYS = "previous_n_days";
    //获取追溯时刻前N秒的数据。（不为0时，取追溯时刻前N秒数据；为0时，按时间区间取数）
    private static final String RETRIEVE_LAST_N_SECONDS = "retrieve_last_n_seconds";
    //数据采样频率，单位：秒。（不为0时，按采样频率在获取的数据中进行采样；为0时，不采样）
    private static final String SAMPLE_RATE = "sample_rate";
    //数据采样方法。（数据采样频率不为0时生效）
    private static final String SAMPLE_METHOD = "sample_method";
    //缺失值填充方法。（数据采样频率不为0时生效）
    private static final String NULL_FILL_METHOD = "null_fill_method";
    //是否剔除噪音数据。
    private static final String IS_NOISE_REMOVED = "is_noise_removed";
    //数据过滤上限。（不为-999999时，则过滤大于上限值的记录；为-999999时，不做上限过滤）
    private static final String DATA_FILTER_UPPER = "data_filter_upper";
    //数据过滤下限。（不为-999999时，则过滤小于下限值的记录；为-999999时，不做下限过滤）
    private static final String DATA_FILTER_LOWER = "data_filter_lower";
    //是否自动转为宽表。
    private static final String IS_PIVOT = "is_pivot";
    //转为宽表后，是否自动将测点编码转换为测点名称。
    private static final String IS_AUTO_TRANS_CODE_TO_NAME = "is_auto_trans_code_to_name";
    //指定读取数据的总条数，0为不指定。（不为0时，采样属性将失效）
    private static final String LIMIT = "limit";
    //指定条数的数据读取方式。（指定读取数据的总条数不为0时生效）
    private static final String ORDER = "order";
    private static final String LAST_METHOD = "last_method";

    private JSONArray config;
    private JSONArray timeRanges;
    private Integer isLatest;
    private Integer previousNDays;
    private Long retrieveLastNSeconds;
    private Integer sampleRate;
    private String sampleMethod;
    private String nullFillMethod;
    private Integer isNoiseRemoved;
    private Double dataFilterUpper;
    private Double dataFilterLower;
    private Integer isPivot;
    private Integer isAutoTransCodeToName;
    private Integer limit;
    private String order;
    private String lastMethod;

    public MeteInputNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.METE_DATA_INPUT;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, CONFIG);
        map.put(2L, TIME_RANGES);
        map.put(3L, IS_LATEST);
        map.put(4L, PREVIOUS_N_DAYS);
        map.put(5L, RETRIEVE_LAST_N_SECONDS);
        map.put(6L, SAMPLE_RATE);
        map.put(7L, SAMPLE_METHOD);
        map.put(8L, NULL_FILL_METHOD);
        map.put(9L, IS_NOISE_REMOVED);
        map.put(10L, DATA_FILTER_UPPER);
        map.put(11L, DATA_FILTER_LOWER);
        map.put(12L, IS_PIVOT);
        map.put(13L, IS_AUTO_TRANS_CODE_TO_NAME);
        map.put(14L, LIMIT);
        map.put(15L, ORDER);
        map.put(16l, LAST_METHOD);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.config = JSONArray.parseArray(configMap.get(CONFIG).getParamValue());
        this.timeRanges = JSONArray.parseArray(configMap.get(TIME_RANGES).getParamValue());
        this.isLatest = Integer.parseInt(configMap.get(IS_LATEST).getParamValue());
        this.previousNDays = Integer.parseInt(configMap.get(PREVIOUS_N_DAYS).getParamValue());
        this.retrieveLastNSeconds = Long.parseLong(configMap.get(RETRIEVE_LAST_N_SECONDS).getParamValue());
        this.sampleRate = Integer.parseInt(configMap.get(SAMPLE_RATE).getParamValue());
        this.sampleMethod = configMap.get(SAMPLE_METHOD).getParamValue();
        this.nullFillMethod = configMap.get(NULL_FILL_METHOD).getParamValue();
        this.isNoiseRemoved = Integer.parseInt(configMap.get(IS_NOISE_REMOVED).getParamValue());
        this.dataFilterUpper = Double.parseDouble(configMap.get(DATA_FILTER_UPPER).getParamValue());
        this.dataFilterLower = Double.parseDouble(configMap.get(DATA_FILTER_LOWER).getParamValue());
        this.isPivot = Integer.parseInt(configMap.get(IS_PIVOT).getParamValue());
        this.isAutoTransCodeToName = Integer.parseInt(configMap.get(IS_AUTO_TRANS_CODE_TO_NAME).getParamValue());
        this.limit = Integer.parseInt(configMap.get(LIMIT).getParamValue());
        this.order = configMap.get(ORDER).getParamValue();
        this.lastMethod = configMap.get(LAST_METHOD).getParamValue();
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
        map.put(CONFIG, this.config);
        map.put(TIME_RANGES, this.timeRanges);
        map.put(IS_LATEST, this.isLatest);
        map.put(PREVIOUS_N_DAYS, this.previousNDays);
        map.put(RETRIEVE_LAST_N_SECONDS, this.retrieveLastNSeconds);
        map.put(SAMPLE_RATE, this.sampleRate);
        map.put(SAMPLE_METHOD, this.sampleMethod);
        map.put(NULL_FILL_METHOD, this.nullFillMethod);
        map.put(IS_NOISE_REMOVED, this.isNoiseRemoved);
        map.put(DATA_FILTER_UPPER, this.dataFilterUpper);
        map.put(DATA_FILTER_LOWER, this.dataFilterLower);
        map.put(IS_PIVOT, this.isPivot);
        map.put(IS_AUTO_TRANS_CODE_TO_NAME, this.isAutoTransCodeToName);
        map.put(LIMIT, this.limit);
        map.put(ORDER, this.order);
        map.put(LAST_METHOD, this.lastMethod);
        return map;
    }

}
