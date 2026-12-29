package com.ikas.ai.spring.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @Description: flow配置类
 * @Author: qi.yilai
 * @Date: 2022/8/15 19:48
 * @Version: 1.0.0
 **/
@ConfigurationProperties(prefix = "modeling.ai.publish.flow.config")
public class PublishFlowPropertiesConfig {

    public static final String RESULT_QUEUE_PUBLISH = "ai.modeling.result_publish";
    public static final String RESULT_EXCHANGE_PUBLISH = "ai.modeling.exchange_publish";

    private int coreSize;

    private int executorPoolSize;

    private int checkInterval;

    private int readyThresholdSize;

    private String flowInvokeHost;

    private int flowThreshold;

    public int getCoreSize() {
        return coreSize;
    }

    public void setCoreSize(int coreSize) {
        this.coreSize = coreSize;
    }

    public int getExecutorPoolSize() {
        return executorPoolSize;
    }

    public void setExecutorPoolSize(int executorPoolSize) {
        this.executorPoolSize = executorPoolSize;
    }

    public int getCheckInterval() {
        return checkInterval;
    }

    public void setCheckInterval(int checkInterval) {
        this.checkInterval = checkInterval;
    }

    public int getReadyThresholdSize() {
        return readyThresholdSize;
    }

    public void setReadyThresholdSize(int readyThresholdSize) {
        this.readyThresholdSize = readyThresholdSize;
    }

    public String getFlowInvokeHost() {
        return flowInvokeHost;
    }

    public void setFlowInvokeHost(String flowInvokeHost) {
        this.flowInvokeHost = flowInvokeHost;
    }

    public int getFlowThreshold() {
        return flowThreshold;
    }

    public void setFlowThreshold(int flowThreshold) {
        this.flowThreshold = flowThreshold;
    }
}
