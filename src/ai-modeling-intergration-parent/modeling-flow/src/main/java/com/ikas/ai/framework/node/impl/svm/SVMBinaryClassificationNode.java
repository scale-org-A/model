package com.ikas.ai.framework.node.impl.svm;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * SVM二分类
 * #API DONE
 */
public class SVMBinaryClassificationNode extends AbstractSVMNode {

    protected final static String CONTEXT_URL = "/api/algorithm/model/svm_classify_binary";

    public SVMBinaryClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.SVM_BINARY_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
