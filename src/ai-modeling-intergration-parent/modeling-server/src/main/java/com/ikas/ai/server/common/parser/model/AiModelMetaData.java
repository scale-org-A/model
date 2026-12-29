package com.ikas.ai.server.common.parser.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description: 解析的建模元数据
 * @Author: qi.yilai
 * @Date: 2022/8/19 14:45
 * @Version: 1.0.0
 **/
@Data
@Builder
public class AiModelMetaData {

     /**
      *      节点map
      *      key - 客户端node uuid
      *      value -节点数据
      */
    private Map<String, NodeMetaData> nodesMap;

    /**
     * key - 客户端的node id
     * value - 客户端节点的配置
     */
    private Map<String, List<NodeConfigMetaData>> configsMap;

    /**
     * 连线
     */
    private List<NodeLineMetaData> lineData;

    public void putNodeMetaData(NodeMetaData nodeMetaData) {
        if (Objects.isNull(nodesMap)) {
            nodesMap = Maps.newHashMap();
        }
        nodesMap.put(nodeMetaData.getId(), nodeMetaData);
    }

    public void putNodeConfigMetaData(NodeConfigMetaData nodeConfigMetaData) {
        if (Objects.isNull(configsMap)) {
            configsMap = Maps.newHashMap();
        }
        List<NodeConfigMetaData> list = configsMap.get(nodeConfigMetaData.getNodeId());
        if (Objects.isNull(list)) {
            list = Lists.newArrayList();
            configsMap.put(nodeConfigMetaData.getNodeId(), list);
        }
        list.add(nodeConfigMetaData);
    }

    public NodeMetaData getNodeMetaData(String nodeInstanceId) {
        if (Objects.isNull(nodesMap)) {
            nodesMap = Maps.newHashMap();
        }
        return nodesMap.get(nodeInstanceId);
    }
}
