package com.ikas.ai.framework.node.impl.LinearRegression;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

/**
 * 线性回归
 */
public class LinearRegressionNode extends AbstractTemplateNode {

    protected final static String CONTEXT_URL = "/api/algorithm/model/linear";

    protected final static String REG_PARAM = "regParam";
    protected final static String ELASTIC_NET_PARAM = "elasticNetParam";

    protected Float regParam;
    protected Float elasticNetParam;


    public LinearRegressionNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                SCALER_TYPE,
                HYPER_PARAMS_CONFIG,
                REG_PARAM,
                ELASTIC_NET_PARAM
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.regParam = Float.valueOf(configMap.get(REG_PARAM).getParamValue());
        this.elasticNetParam = Float.valueOf(configMap.get(ELASTIC_NET_PARAM).getParamValue());
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.LINEAR_REGRESSION;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> paramsMap = super.params();
        paramsMap.put(REG_PARAM, this.regParam);
        paramsMap.put(ELASTIC_NET_PARAM, this.elasticNetParam);
        return paramsMap;
    }
}
