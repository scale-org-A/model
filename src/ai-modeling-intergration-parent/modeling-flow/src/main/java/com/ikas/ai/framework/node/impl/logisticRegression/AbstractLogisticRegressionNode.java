package com.ikas.ai.framework.node.impl.logisticRegression;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractLogisticRegressionNode extends AbstractTemplateNode {
    protected static final String MAX_ITER = "maxIter";
    protected static final String THRESHOLD = "threshold";
    protected static final String REG_PARAM = "regParam";
    protected static final String ELASTIC_NET_PARAM = "elasticNetParam";
    protected static final String TOL = "tol";

    protected Float regParam;
    protected Float elasticNetParam;
    protected Float tol;

    public AbstractLogisticRegressionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                MAX_ITER,
                THRESHOLD,
                REG_PARAM,
                ELASTIC_NET_PARAM,
                TOL,
                SCALER_TYPE,
                HYPER_PARAMS_CONFIG
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.regParam = Float.valueOf(configMap.get(REG_PARAM).getParamValue());
        this.elasticNetParam = Float.valueOf(configMap.get(ELASTIC_NET_PARAM).getParamValue());
        this.tol = Float.valueOf(configMap.get(TOL).getParamValue());
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> paramsMap = super.params();
        paramsMap.put(REG_PARAM, this.regParam);
        paramsMap.put(ELASTIC_NET_PARAM, this.elasticNetParam);
        paramsMap.put(TOL, this.tol);
        return paramsMap;
    }
}
