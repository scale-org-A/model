package com.ikas.ai.framework.node.impl.lightgbm;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

public class LightgbmMulticlassClassificationNode extends AbstractLightGbmNode {

    protected final static String CONTEXT_URL = "";

    public LightgbmMulticlassClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.LIGHTGBM_MULTICLASS_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
