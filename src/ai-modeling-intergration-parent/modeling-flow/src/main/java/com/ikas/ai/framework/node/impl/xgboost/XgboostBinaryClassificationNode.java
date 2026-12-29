package com.ikas.ai.framework.node.impl.xgboost;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * XGBOOST二分类
 * #API DONE
 */
public class XgboostBinaryClassificationNode extends AbstractXgboostNode {

    protected final static String CONTEXT_URL = "/api/algorithm/model/xgboost_classify_binary";

    public XgboostBinaryClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.XGBOOST_BINARY_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
