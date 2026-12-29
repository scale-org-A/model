package com.ikas.ai.framework.event.listener;


import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.MessageStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description: 消费算法结果数据
 * @Author: qi.yilai
 * @Date: 2022/8/12 14:32
 * @Version: 1.0.0
 **/
@Slf4j
public abstract class AbstractMessageQueueListener implements MessageQueueListener<JSONObject> {
    protected static final String FLOW_ID = "flow_id";
    protected static final String FLOW_EVENT_LOOP_TYPE = "flow_event_loop_type";
    protected static final String FLOW_INSTANCE_ID = "flow_instance_id";
    protected static final String NODE_ID = "node_id";
    protected static final String NODE_INSTANCE_ID = "node_instance_id";
    protected static final String PROJECT_ID = "project_id";
    protected static final String PARENT_NODE_INSTANCE_ID = "parent_node_instance_id";

    protected static final String STATUS = "status";
    protected static final String MESSAGE = "message";
    protected static final String WARNING = "warning";

    protected static final String RESULT = "result";

    @Override
    public boolean onConsume(JSONObject message) {
        Long flowId = message.getLong(FLOW_ID);
        Long flowInstanceId = message.getLong(FLOW_INSTANCE_ID);
        Long nodeId = message.getLong(NODE_ID);
        Long projectId = message.getLong(PROJECT_ID);
        Long nodeInstanceId = message.getLong(NODE_INSTANCE_ID);
        Long parentNodeInstanceId = message.getLong(PARENT_NODE_INSTANCE_ID);
        Integer flowEventLoopType = message.getInteger(FLOW_EVENT_LOOP_TYPE);

        Integer status = message.getInteger(STATUS);
        String msg = message.getString(MESSAGE);
        String warning = message.getString(WARNING);
        JSONObject result = message.getJSONObject(RESULT);

        log.info("receive message from rabbitmq, message flowId={},flowInstanceId={}, nodeId={}, projectId={}, nodeInstanceId={}, flowEventLoopType={}, status={}",
                flowId, flowInstanceId, nodeId, projectId, nodeInstanceId, flowEventLoopType, status);

        // 将mq消息的状态转换成 节点的状态
        if (status == MessageStatus.SUCCESS.getStatus()) {
            status = AlgorithmNodeStatus.SUCCESS.getStatus();
        } else {
            status = AlgorithmNodeStatus.FAILURE.getStatus();
        }

        return doConsume(projectId, flowId, flowEventLoopType, flowInstanceId, parentNodeInstanceId, nodeId, nodeInstanceId, status, msg, warning, result);
    }

    public abstract boolean doConsume(Long projectId, Long flowId,  Integer flowEventLoopType, Long flowInstanceId, Long parentNodeInstanceId, Long nodeId, Long nodeInstanceId, Integer status, String msg, String warning, JSONObject result);
}
