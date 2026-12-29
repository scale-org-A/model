package com.ikas.ai.framework.node.impl.zhjp;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.Node;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @author: xu.yi
 * @create time: 2024/3/18
 * @Description: VBM预测（智慧监盘）
 */
@SuppressWarnings("all")
public class VBMPredictionZHJPNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {
    private static final String INPUT_PARAMS = "input_params";
    private static final String CONTEXT_URL = "/api/algorithm/warn/ims_vbm";

    private static final String DIST_METRIC = "dist_metric";
    private static final String MS= "ms";
    private static final String VSG= "vsg";
    private static final String ALPHA = "alpha";
    private static final String NAN_RATIO= "nan_ratio";
    private static final String CACHE_ID = "cache_id";

    private String distMetric;

    private Integer ms;

    private Boolean vsg;

    private Float alpha;

    private Float nanRatio;

    private String cacheId;



    public VBMPredictionZHJPNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    /**
     *  输入有3个节点，
     *  1：DF1 ~ DF100 最多100个数据集作为入参
     *
     * @param inFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerInFlowDirection(FlowDirection inFlowDirection, JSONObject jsonObject) {
        String tableName = (String)jsonObject.remove(TABLE_NAME);
        String dataFrameName = (String)jsonObject.remove(DATA_FRAME_NAME);
        String modelPath = (String)jsonObject.remove(MODEL_PATH);

        // python扩展编程输入数据集
        if (FlowDirection.isInputDEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForD(inFlowDirection, jsonObject, tableName, dataFrameName);
        } else if (FlowDirection.isInputMEnum(inFlowDirection)) {
            FlowDirectionUtils.handlerInputForM(inFlowDirection, jsonObject, modelPath);
        }
    }

    @Override
    public void fillPreviousResult(Node previous, JSONObject result) {
        if (Objects.isNull(this.previousResult)) {
            previousResult = converter.convert(result);;
        } else {
            JSONObject oldInputParams = (JSONObject) previousResult.remove(INPUT_PARAMS);
            if (Objects.isNull(oldInputParams)) {
                oldInputParams = new JSONObject();
            }
            JSONObject newInputParams = (JSONObject) result.remove(INPUT_PARAMS);
            if (Objects.nonNull(newInputParams)) {
                oldInputParams.putAll(newInputParams);
            }

            previousResult = converter.concat(previousResult, result);
            previousResult.put(INPUT_PARAMS, oldInputParams);
        }
        removeUselessProperties();
    }

    @Override
    public NodeType type() {
        return NodeType.VBM_PREDICTION_ZHJP;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1L, DIST_METRIC);
        map.put(2L, MS);
        map.put(3L, VSG);
        map.put(4L, ALPHA);
        map.put(5L, NAN_RATIO);
        map.put(6L, CACHE_ID);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.distMetric = configMap.get(DIST_METRIC).getParamValue();
        this.ms = Integer.valueOf(configMap.get(MS).getParamValue());
        this.vsg = Boolean.valueOf(configMap.get(VSG).getParamValue());
        this.alpha = Float.valueOf(configMap.get(ALPHA).getParamValue());
        this.nanRatio = Float.valueOf(configMap.get(NAN_RATIO).getParamValue());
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
        Map<String, Object> map = Maps.newHashMap();
        map.put(DIST_METRIC, this.distMetric);
        map.put(MS, this.ms);
        map.put(VSG, this.vsg);
        map.put(ALPHA, this.alpha);
        map.put(NAN_RATIO, this.nanRatio);
        map.put(CACHE_ID,this.cacheId);
        return map;
    }
}