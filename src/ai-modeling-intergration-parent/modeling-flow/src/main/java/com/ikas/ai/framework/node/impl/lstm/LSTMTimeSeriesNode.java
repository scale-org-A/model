package com.ikas.ai.framework.node.impl.lstm;

import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.flow.Flow;
import com.ikas.ai.framework.model.NodeConfig;
import com.ikas.ai.framework.node.impl.AbstractTemplateNode;

import java.util.Map;

public class LSTMTimeSeriesNode extends AbstractTemplateNode {
    protected final static String CONTEXT_URL = "";

    protected final static String NUM_HIDDEN ="num_hidden";
    protected final static String NUM_NEURONS ="num_neurons";
    protected final static String ACTIVATION = "activation";
    protected final static String INIT_WEIGHT = "int_weight";
    protected final static String LEARNING_RATE = "learning_rate";
    protected final static String BATCH_SIZE = "batch_size";
    protected final static String EPOCHES = "epoches";
    protected final static String OPTIMIZER = "optimizer";
    protected final static String SEED = "seed";
    protected final static String SEQ_PATTERN = "seq_pattern";
    protected final static String N_FEATURES ="n_features";
    protected final static String TIMESTEPS = "timesteps";
    protected final static String PREDICT_STEP = "predict_step";

    protected Integer numHidden;
    protected Integer numNeurons;
    protected String activation;
    protected String initWeight;
    protected Float learningRate;
    protected Integer batchSize;
    protected Integer epoches;
    protected String optimizer;
    protected Integer seed;
    protected Integer seqPattern;
    protected Integer nFeature;
    protected Integer timesteps;
    protected Integer predictStep;

    public LSTMTimeSeriesNode(String name, Long nodeId, Long instanceId, String remoteHost, Flow flow, Map<String, NodeConfig> configMap) {
        super(name, nodeId, instanceId, remoteHost, flow, configMap,
                MODEL_PATH_DIR,
                MODEL_FILENAME_PREFIX,
                NUM_HIDDEN,
                NUM_NEURONS,
                ACTIVATION,
                INIT_WEIGHT,
                LEARNING_RATE,
                BATCH_SIZE,
                EPOCHES,
                OPTIMIZER,
                SEED,
                SEQ_PATTERN,
                N_FEATURES,
                TIMESTEPS,
                PREDICT_STEP
                );
    }

    /**
     * 节点类型
     *
     * @return
     */
    @Override
    public NodeType type() {
        return NodeType.LSTM_TIME_SERIES;
    }

    @Override
    public String contextUrl() {
        return this.CONTEXT_URL;
    }
}
