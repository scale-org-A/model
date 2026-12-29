package com.ikas.ai.framework.node.impl.nativeBayes;

import com.google.common.collect.Lists;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstarctBayesNode extends AbstractTemplateNode {

    protected final static String SMOOTHING = "smoothing";
    protected final static String MODEL_TYPE = "model_type";

    protected Integer smoothing;
    protected String modelType;
    public AbstarctBayesNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                SCALER_TYPE,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                SMOOTHING,
                MODEL_TYPE
                );
    }
}
