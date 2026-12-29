package com.ikas.ai.framework.node.impl.lightgbm;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

/**
 * @link https://alidocs.dingtalk.com/i/nodes/Gl6Pm2Db8DDazZq4fr6np2a78xLq0Ee4?corpId=
 * @author li.hexian
 * lightgbm
 * #NO API YET
 */
public abstract class AbstractLightGbmNode extends AbstractTemplateNode {

    protected static final String N_ESTIMATORS = "n_estimations";
    protected static final String MAX_DEPTH = "max_depth";
    protected static final String LEARNING_RATE = "learning_rate";
    protected static final String BOOSTING = "boosting";
    protected Integer nEstimators;
    protected Integer maxDepth;
    protected Float learningRate;
    protected String boosting;

    public AbstractLightGbmNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap){
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                N_ESTIMATORS,
                MAX_DEPTH,
                LEARNING_RATE,
                BOOSTING,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX
                );
    }

}


