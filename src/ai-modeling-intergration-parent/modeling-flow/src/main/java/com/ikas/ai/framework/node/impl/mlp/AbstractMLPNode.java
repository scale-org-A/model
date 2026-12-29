package com.ikas.ai.framework.node.impl.mlp;

import com.google.common.collect.Lists;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public abstract class AbstractMLPNode extends AbstractTemplateNode {

    protected final static String SEED = "seed";
    protected final static String MAX_ITER = "max_iter";
    protected final static String LAYERS = "layers";
    protected final static String SOLVER = "solver";
    protected final static String STEP_SIZE = "step_size";
    protected final static String TOL = "tol";
    protected final static String MINI_BATCH_SIZE = "mini_batch_size";

    protected Integer seed;
    protected Integer maxIter;
    protected Integer layers;
    protected String solver;
    protected String stepSize;
    protected Float tol;
    protected Integer minBatchSize;

    public AbstractMLPNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                SEED,
                MAX_ITER,
                LAYERS,
                SOLVER,
                STEP_SIZE,
                TOL,
                MINI_BATCH_SIZE,
                HYPER_PARAMS_CONFIG
        );
    }

}
