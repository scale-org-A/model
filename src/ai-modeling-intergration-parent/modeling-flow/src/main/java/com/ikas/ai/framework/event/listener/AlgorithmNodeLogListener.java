package com.ikas.ai.framework.event.listener;

import com.ikas.ai.framework.event.NodeEvent;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * @Description: 算法节点日志记录
 * @Author: qi.yilai
 * @Date: 2022/8/11 11:39
 * @Version: 1.0.0
 **/
@Slf4j
public class AlgorithmNodeLogListener implements NodeListener {

    @Override
    public boolean fireEvent(NodeEvent event) {
        log.debug("节点信息-nodeId: {}, nodeInstance:{}, nodeType:{}, nodeName:{}, status:{}, event:{}",
                event.getOwner().nodeId(),
                event.getOwner().instanceId(),
                event.getOwner().type().getCode(),
                event.getOwner().type().getNodeName(),
                event.getOwner().status().getCode(),
                Objects.isNull(event.getTarget()) ? "" : event.getTarget().toString());
        return true;
    }
}
