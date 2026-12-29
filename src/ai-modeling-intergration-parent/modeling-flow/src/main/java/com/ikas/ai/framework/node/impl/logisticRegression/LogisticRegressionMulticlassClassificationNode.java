package com.ikas.ai.framework.node.impl.logisticRegression;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;

import java.util.Map;

/**
 * 逻辑回归多分类
 * #API DONE
 */
public class LogisticRegressionMulticlassClassificationNode extends AbstractLogisticRegressionNode{

    protected final static String CONTEXT_URL = "/api/algorithm/model/logistic_classify_multi";

    public LogisticRegressionMulticlassClassificationNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap);
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.LOGISTIC_REGRESSION_MULTICLASS_CLASSIFICATION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
