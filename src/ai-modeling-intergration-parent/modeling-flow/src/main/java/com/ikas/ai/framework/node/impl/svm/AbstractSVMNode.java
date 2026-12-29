package com.ikas.ai.framework.node.impl.svm;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractSVMNode extends AbstractTemplateNode {
    protected final static String REG_PARAM = "regParam";

    protected Float regParam;

    public AbstractSVMNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                REG_PARAM,
                SCALER_TYPE,
                MAX_ITER,
                HYPER_PARAMS_CONFIG
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.regParam = Float.valueOf(configMap.get(REG_PARAM).getParamValue());
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> paramsMap = super.params();
        paramsMap.put(REG_PARAM, this.regParam);
        return paramsMap;
    }
}
