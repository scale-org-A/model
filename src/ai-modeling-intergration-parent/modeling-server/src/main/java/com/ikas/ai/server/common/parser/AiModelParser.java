package com.ikas.ai.server.common.parser;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.common.parser.model.AiModelMetaData;
import com.ikas.ai.server.common.parser.model.NodeConfigMetaData;
import com.ikas.ai.server.common.parser.model.NodeLineMetaData;
import com.ikas.ai.server.common.parser.model.NodeMetaData;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: ai建模画布解析
 * @Author: qi.yilai
 * @Date: 2022/8/19 13:55
 * @Version: 1.0.0
 **/
@Slf4j
public class AiModelParser {
    private static final String NODES = "nodes";
    private static final String EDGES = "edges";

    private static final String DATA = "data";
    private static final String ID = "id";
    private static final String NODE_TYPE_ID = "nodeTypeId";
    private static final String NODE_TYPE_NAME = "nodeTypeName";
    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final String CONFIG = "config";
    private static final String PARAM_NAME = "paramName";
    private static final String PARAM_INDEX = "paramIndex";
    private static final String PARAM_VALUE = "paramValue";

    private static final String SOURCE = "source";
    private static final String TARGET = "target";
    private static final String CELL = "cell";
    private static final String STATUS = "status";
    private static final String CACHE = "cache";

    private static final String OUTPUT = "output";
    private static final String INPUT = "input";
    private static final String VALUE = "value";
    private static final String TYPE = "type";
    private static final String PARAM_PORT = "paramPort";

    private static final String MODEL_DIRECTION = "MODEL";
    private static final String DATA_DIRECTION = "DATA";
    private static final String R_DIRECTION = "R";
    private static final String P_DIRECTION = "P";
    private static final String MODEL = "model";
    private static final String R = "r";
    private static final String P = "p";

    private static final String PROP_EXPRESSIONS = "propExpressions";
    private static final String ATTACH_VALUE = "attachValue";
    private static final String EXPRESSION = "expression";
    private static final String EQ = "=";


    /**
     * 解析画布
     *
     * @param content
     * @return
     */
    public static AiModelMetaData parse(String content) {
        JSONObject root = JSON.parseObject(content);
        JSONArray nodes = root.getJSONArray(NODES);
        JSONArray edges = root.getJSONArray(EDGES);

        AiModelMetaData aiModelMetaData = AiModelMetaData.builder().lineData(Lists.newArrayList()).nodesMap(Maps.newHashMap()).configsMap(Maps.newHashMap()).build();

        for (int i = 0; i < nodes.size(); i++) {
            JSONObject node = nodes.getJSONObject(i);
            parseNode(aiModelMetaData, node);
        }

        List<NodeLineMetaData> lineMetaDataList = Lists.newArrayList();
        for (int i = 0; i < edges.size(); i++) {
            JSONObject edge = edges.getJSONObject(i);
            lineMetaDataList.add(parseEdge(aiModelMetaData, edge));
        }
        aiModelMetaData.setLineData(lineMetaDataList);
        return aiModelMetaData;
    }

    /**
     * 解析算法节点
     *
     * @param aiModelMetaData
     * @param node
     */
    private static void parseNode(AiModelMetaData aiModelMetaData, JSONObject node) {
        // 读取节点类型、名称
        JSONObject data = node.getJSONObject(DATA);
        String nodeId = node.getString(ID);
        long modelProcNodeTypeId = data.getLongValue(NODE_TYPE_ID);
        String modelProcNodeTypeName = data.getString(NODE_TYPE_NAME);
        String name = data.getString(NAME);
        String description = data.getString(DESCRIPTION);
        int nodeStatus = (Integer)data.getOrDefault(STATUS, 0);
        Integer cache = (Integer)data.getOrDefault(CACHE, 1);

        NodeMetaData nodeMetaData = NodeMetaData.builder().id(nodeId).modelProcNodeTypeId(modelProcNodeTypeId)
                .modelProcNodeTypeName(modelProcNodeTypeName).name(name).description(description).cache(cache.byteValue()).nodeStatus(nodeStatus).build();
        aiModelMetaData.putNodeMetaData(nodeMetaData);

        // 读取参数配置
        JSONArray configs = data.getJSONArray(CONFIG);
        for (int i = 0; i < configs.size(); i++) {
            JSONObject config = configs.getJSONObject(i);
            String paramName = config.getString(PARAM_NAME);
            Long paramIndex = config.getLong(PARAM_INDEX);
            String paramValue = config.getString(PARAM_VALUE);

            NodeConfigMetaData nodeConfigMetaData = NodeConfigMetaData.builder().nodeId(nodeId).paramName(paramName).paramIndex(paramIndex).paramValue(paramValue).build();
            aiModelMetaData.putNodeConfigMetaData(nodeConfigMetaData);
        }

        //读取流程参数表达式
        if (data.containsKey(PROP_EXPRESSIONS)) {
            JSONArray props = data.getJSONArray(PROP_EXPRESSIONS);
            List<String> expressions = props.stream().map(t -> {
                JSONObject prop = (JSONObject) t;
                return prop.getString(PARAM_NAME) +  EQ + prop.getString(EXPRESSION);
            }).collect(Collectors.toList());
            nodeMetaData.setPropExpressions(expressions);
        }

        JSONArray outs = data.getJSONArray(OUTPUT);
        Map<String, String> marksMap = Maps.newHashMap();
        Map<String, String> inputPortTypes = Maps.newHashMap();
        Map<String, String> outputPortTypes = Maps.newHashMap();

        for (int i = 0; i < outs.size(); i++) {
            JSONObject out = outs.getJSONObject(i);
            String value = out.getString(VALUE);
            String type = out.getString(TYPE);
            outputPortTypes.put(value, type);
            if (value.equals(OUTPUT)) {
                continue;
            }
            marksMap.put(value, data.getString(value));
        }
        JSONArray ins = data.getJSONArray(INPUT);
        for (int i = 0; i < ins.size(); i++) {
            JSONObject out = ins.getJSONObject(i);
            String value = out.getString(VALUE);
            String type = out.getString(TYPE);
            inputPortTypes.put(value, type);
            if (value.equals(INPUT)) {
                continue;
            }
            marksMap.put(value, data.getString(value));
        }
        nodeMetaData.setMarks(marksMap);
        nodeMetaData.setInputPortTypes(inputPortTypes);
        nodeMetaData.setOutputPortTypes(outputPortTypes);

        JSONObject paramPort = data.getJSONObject(PARAM_PORT);
        if (Objects.nonNull(paramPort)) {
            String value = paramPort.getString(VALUE);
            String type = paramPort.getString(TYPE);
            if (type.equals(P)) {
                nodeMetaData.setInputParamPortType(value);
            }
        }
    }

    /**
     * 解析 连线
     *
     * @param aiModelMetaData
     * @param edge
     */
    private static NodeLineMetaData parseEdge(AiModelMetaData aiModelMetaData, JSONObject edge) {
        JSONObject source = edge.getJSONObject(SOURCE);
        String fromNodeId = source.getString(CELL);
        JSONObject data = edge.getJSONObject(DATA);
        JSONObject target = edge.getJSONObject(TARGET);
        String toNodeId = target.getString(CELL);

        String sourcePort = null;
        String targetPort = null;
        String direction = null;
        String attachValue = null;
        if (Objects.nonNull(data)) {
            sourcePort = data.getString(SOURCE);
            targetPort = data.getString(TARGET);
            attachValue = data.getString(ATTACH_VALUE);

            NodeMetaData fromNodeMetaData = aiModelMetaData.getNodeMetaData(fromNodeId);
            NodeMetaData toNodeMetaData = aiModelMetaData.getNodeMetaData(toNodeId);
            String outType = fromNodeMetaData.getOutputPortTypes().get(sourcePort);
            String inType = toNodeMetaData.getInputPortTypes().get(targetPort);
            String pType = toNodeMetaData.getInputParamPortType();
            if (outType.equals(DATA) && inType.equals(DATA)) {
                direction = DATA_DIRECTION;
            } else if ((outType.equals(MODEL) && inType.equals(MODEL))) {
                direction = MODEL_DIRECTION;
            } else if (outType.equals(R) && inType.equals(R)) {
                direction = R_DIRECTION;
            } else if(outType.equals(P) && pType.equals(targetPort)) {
                direction = P_DIRECTION;
            } else {
                throw new BusinessException("画布连线异常，算法节点端口D和M不能交叉");
            }
        }
        return NodeLineMetaData.builder().fromNodeId(fromNodeId).toNodeId(toNodeId).source(sourcePort).target(targetPort).direction(direction).attachValue(attachValue).build();
    }
}
