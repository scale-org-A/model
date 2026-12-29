package com.ikas.ai.framework.node.impl.route;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.framework.converter.Converter;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractAlgorithmNode;
import com.ikas.ai.framework.util.FlowDirectionUtils;

import java.util.Map;
import java.util.Objects;

/**
 * @Description: 路由算法抽象类（所谓路由就是条件分支，达到条件才能执行该链路分支，不能达到条件无法执行该链路分支）
 * @Author: qi.yilai
 * @Date: 2024/5/21 17:00
 * @Version: 1.0.0
 **/
public abstract class AbstractRouteAlgorithmNode extends AbstractAlgorithmNode<JSONObject, JSONObject> {

    private static final String ROUTES = "routes";

    public AbstractRouteAlgorithmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Converter<JSONObject, JSONObject> converter, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, converter, configMap);
    }

    @Override
    public synchronized Map<FlowDirection, Boolean> finish(Integer statusCode, String message, String warning, JSONObject result) {
        super.finish(statusCode, message, warning, result);
        if (!result.containsKey(ROUTES)) {
            return Maps.newHashMap();
        }
        JSONObject tmpResult = result.getJSONObject(ROUTES);
        Map<FlowDirection, Boolean> routeResult = Maps.newHashMap();
        tmpResult.keySet().forEach(key -> {
            FlowDirection flowDirection = FlowDirectionUtils.convertOutputForD(key);
            if (Objects.nonNull(flowDirection)) {
                routeResult.put(flowDirection, tmpResult.getBoolean(key));
            }
        });
        return routeResult;
    }
}
