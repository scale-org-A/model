package com.ikas.ai.framework.node.impl.xgboost;

import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

/**
 * @link https://alidocs.dingtalk.com/i/nodes/gXMGnr6AkOP810Qkra7qJybeZRxlzopj?corpId=
 * @author li.hexian
 * xgboost
 */
public abstract class AbstractXgboostNode extends AbstractTemplateNode {

    protected static final String MAX_DEPTH = "max_depth";
    protected static final String LEARNING_RATE = "learning_rate";
    protected static final String BOOSTER = "booster";
    protected static final String REG_ALPHA = "reg_alpha";
    protected static final String REG_LAMBDA = "reg_lambda";

    protected String booster;
    protected Float regAlpha;
    protected Float regLambda;

    public AbstractXgboostNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap){
        super(name, nodeId, instanceId, remoteHost, flow,configMap,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                SCALER_TYPE,
                HYPER_PARAMS_CONFIG,
                N_ESTIMATORS,
                MAX_DEPTH,
                LEARNING_RATE,
                BOOSTER,
                REG_ALPHA,
                REG_LAMBDA
                );
    }

    @Override
    public void initParams(Map<String, NodeConfig> configMap) {
        super.initParams(configMap);
        this.booster = configMap.get(BOOSTER).getParamValue();
        this.regAlpha = Float.valueOf(configMap.get(REG_ALPHA).getParamValue());
        this.regLambda = Float.valueOf(configMap.get(REG_LAMBDA).getParamValue());
    }

    @Override
    public Map<String, Object> params() {
        Map<String, Object> paramsMap = super.params();
        paramsMap.put(BOOSTER, this.booster);
        paramsMap.put(REG_ALPHA, this.regAlpha);
        paramsMap.put(REG_LAMBDA, this.regLambda);
        return paramsMap;
    }
}
