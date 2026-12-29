package com.ikas.ai.framework.node.impl.svm;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * SVM多分类
 * #API DONE
 */
public class SVMMulticlassClassificationNode extends AbstractSVMNode {

    protected final static String CONTEXT_URL = "/api/algorithm/model/svm_classify_multi";

    public SVMMulticlassClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.SVM_MULTICLASS_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
