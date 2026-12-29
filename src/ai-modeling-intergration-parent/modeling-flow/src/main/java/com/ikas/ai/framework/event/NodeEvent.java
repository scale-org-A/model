package com.ikas.ai.framework.event;

import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.node.Node;
import lombok.Data;

/**
 * @Description: 算法节点事件
 * @Author: qi.yilai
 * @Date: 2022/8/11 10:57
 * @Version: 1.0.0
 **/
@Data
public class NodeEvent extends Event {

    private AlgorithmNodeStatus status;

    private Node owner;
}
