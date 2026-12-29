package com.ikas.ai.framework.node.impl.route;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.EmptyConverter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 数据路由(通过条件控制流程下游分支)
 * @Author: qi.yilai
 * @Date: 2024/5/24 11:28
 * @Version: 1.0.0
 **/
public class DataRouteAlgorithmNode extends AbstractRouteAlgorithmNode {
    private static final String CONTEXT_URL = "/api/algorithm/data/data_route";
    private static final String TABLE_NAME_FORMAT = "df%d_table_name";

    private static final String CONFIG = "config";

    private JSONArray config;

    public DataRouteAlgorithmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, new EmptyConverter(), configMap);
    }

    @Override
    public NodeType type() {
        return NodeType.DATA_ROUTE;
    }

    @Override
    public Map<Long, String> nodeConfigs() {
        Map<Long, String> map = Maps.newHashMap();
        map.put(1l, CONFIG);
        return map;
    }

    @Override
    public void doReady() {

    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        this.config = JSON.parseArray(configMap.get(CONFIG).getParamValue());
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
        return map;
    }

    /**
     * 1 ：DF1 ~ DF100 最多100个数据集输出 -》 转换成 table_name 、data_frame_name 作为下一个算法的输入
     *
     * @param outFlowDirection
     * @param jsonObject
     */
    @Override
    public void handlerOutFlowDirection(FlowDirection outFlowDirection, JSONObject jsonObject) {
        if (FlowDirection.isOutputDEnum(outFlowDirection)) {
            FlowDirectionUtils.handlerOutputForD(outFlowDirection, jsonObject);
        }
    }

    @Override
    public Collection<String> resultCollections() {
        if (Objects.isNull(result)) {
            return Lists.newArrayList();
        }
        if (result instanceof JSONObject) {
            List<String> collections = Lists.newArrayList();
            for (int i = 1; i <= 100; i++) {
                String tableNameKey = String.format(TABLE_NAME_FORMAT, i);
                if (result.containsKey(tableNameKey)) {
                    collections.add(result.getString(tableNameKey));
                }
            }
            return collections;
        }
        return Lists.newArrayList();
    }
}
