package com.ikas.ai.framework.model;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.enums.FlowDirection;
import lombok.Data;

import java.util.Map;
import java.util.Objects;

/**
 * @Description: 临时存储前置节点传递的流程参数
 * @Author: qi.yilai
 * @Date: 2024/1/5 11:32
 * @Version: 1.0.0
 **/
@Data
public class NodePropertiesContainer {

    /**
     * 生成流程参数算法生成的流程参数
     */
    private JSONObject p;

    /**
     * 模型产生的流程参数
     */
    private JSONObject m;

    /**
     * 多个模型输入产生的流程参数
     */
    private Map<FlowDirection, JSONObject> mMap = Maps.newHashMap();

    /**
     * 数据集参数的流程参数
     */
    private JSONObject d;

    /**
     * 多个数据集输入产生的流程参数
     */
    private Map<FlowDirection, JSONObject> dMap = Maps.newHashMap();

    /**
     * 专家知识库参数的流程参数
     */
    private JSONObject r;

    /**
     * 多个专家知识库输入产生的流程参数
     */
    private Map<FlowDirection, JSONObject> rMap = Maps.newHashMap();

    public void putModelMap(FlowDirection flowDirection, JSONObject jsonObject) {
        mMap.put(flowDirection, jsonObject);
    }

    public void putDataMap(FlowDirection flowDirection, JSONObject jsonObject) {
        dMap.put(flowDirection, jsonObject);
    }

    public void putResultMap(FlowDirection flowDirection, JSONObject jsonObject) {
        rMap.put(flowDirection, jsonObject);
    }

    public void clear() {
        p = null;
        d = null;
        m = null;
        r = null;
        mMap.clear();;
        dMap.clear();
        rMap.clear();
    }

    public void clearP() {
        p = null;
    }

    /**
     * 当出现多个输入，覆盖优先级规则如下：
     *  p > dMap(多个d输入) > mMap (多个m输入) > rMap(多个R输入) > d(单个d输入) > m（单个m输入） > r(单个r输入)
     *
     *  多个输入，例如多个d输入，INPUT_D1 > INPUT_D2 > ... INPUT_D100,   多个M和R输入类似
     *
     *  优先越低，如果出现相同的流程参数，越容易被覆盖。
     *
     * @return
     */
    public JSONObject getProperties() {
        JSONObject jsonObject = new JSONObject();
        if (Objects.nonNull(r)) {
            jsonObject.putAll(r);
        }

        if (Objects.nonNull(m)) {
            jsonObject.putAll(m);
        }

        if (Objects.nonNull(d)) {
            jsonObject.putAll(d);
        }

        if (Objects.nonNull(rMap)) {
            String inputFlowDirection = "INPUT_R%d";
            for (int i = 100 ; i > 0; i--) {
                FlowDirection flowDirection = FlowDirection.of(String.format(inputFlowDirection, i));
                JSONObject param = rMap.get(flowDirection);
                if (Objects.nonNull(param)) {
                    jsonObject.putAll(param);
                }
            }
        }

        if (Objects.nonNull(mMap)) {
            String inputFlowDirection = "INPUT_M%d";
            for (int i = 100 ; i > 0; i--) {
                FlowDirection flowDirection = FlowDirection.of(String.format(inputFlowDirection, i));
                JSONObject param = mMap.get(flowDirection);
                if (Objects.nonNull(param)) {
                    jsonObject.putAll(param);
                }
            }
        }

        if (Objects.nonNull(dMap)) {
            JSONObject param = dMap.get(FlowDirection.LEFT_TABLE_NAME);
            if (Objects.nonNull(param)) {
                jsonObject.putAll(param);
            }

            param = dMap.get(FlowDirection.RIGHT_TABLE_NAME);
            if (Objects.nonNull(param)) {
                jsonObject.putAll(param);
            }

            String inputFlowDirection = "INPUT_D%d";
            for (int i = 100 ; i > 0; i--) {
                FlowDirection flowDirection = FlowDirection.of(String.format(inputFlowDirection, i));
                param = dMap.get(flowDirection);
                if (Objects.nonNull(param)) {
                    jsonObject.putAll(param);
                }
            }
        }

        if (Objects.nonNull(p)) {
            jsonObject.putAll(p);
        }
        return jsonObject;
    }

    public Map<String, Object> getPropertiesMap() {
        return getProperties().getInnerMap();
    }

    public NodePropertiesContainer copy() {
        NodePropertiesContainer nodePropertiesContainer = new NodePropertiesContainer();
        if (Objects.nonNull(p)) {
            nodePropertiesContainer.p = new JSONObject();
            nodePropertiesContainer.p.putAll(p);
        }
        if (Objects.nonNull(m)) {
            nodePropertiesContainer.m = new JSONObject();
            nodePropertiesContainer.m.putAll(m);
        }
        if (Objects.nonNull(d)) {
            nodePropertiesContainer.d = new JSONObject();
            nodePropertiesContainer.d.putAll(d);
        }
        if (Objects.nonNull(r)) {
            nodePropertiesContainer.r = new JSONObject();
            nodePropertiesContainer.r.putAll(r);
        }
        for (Map.Entry<FlowDirection, JSONObject> entry : mMap.entrySet()) {
            nodePropertiesContainer.mMap.put(entry.getKey(), new JSONObject());
            nodePropertiesContainer.mMap.get(entry.getKey()).putAll(entry.getValue());
        }
        for (Map.Entry<FlowDirection, JSONObject> entry : dMap.entrySet()) {
            nodePropertiesContainer.dMap.put(entry.getKey(), new JSONObject());
            nodePropertiesContainer.dMap.get(entry.getKey()).putAll(entry.getValue());
        }
        for (Map.Entry<FlowDirection, JSONObject> entry : rMap.entrySet()) {
            nodePropertiesContainer.rMap.put(entry.getKey(), new JSONObject());
            nodePropertiesContainer.rMap.get(entry.getKey()).putAll(entry.getValue());
        }

        return nodePropertiesContainer;
    }

    /**
     * 循环完成产生的流程参数更新到循环开始节点，放置到P
     *
     * @param props
     */
    public void updateNodePropertiesContainer(JSONObject props) {
        JSONObject jsonObject = getProperties();
        if (Objects.isNull(p)) {
            p = new JSONObject();
        }
        props.forEach((k, v) -> {
            if (jsonObject.containsKey(k)) {
                p.put(k, v);
            }
        });
    }

    public void putPropertyForCycle(String key, Object value) {
        if (Objects.isNull(p)) {
            p = new JSONObject();
        }
        p.put(key, value);
    }
}
