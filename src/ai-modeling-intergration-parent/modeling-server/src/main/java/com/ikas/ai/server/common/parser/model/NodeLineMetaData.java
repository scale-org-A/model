package com.ikas.ai.server.common.parser.model;

import lombok.Builder;
import lombok.Data;

/**
 * @Description: 节点连线元数据
 * @Author: qi.yilai
 * @Date: 2022/8/19 15:11
 * @Version: 1.0.0
 **/
@Data
@Builder
public class NodeLineMetaData {

    // 客户端节点id
    private String fromNodeId;

    // 客户端节点id
    private String toNodeId;

    // 可能标记端口
    private String source;

    // 可能标记端口
    private String target;
    // 流向
    private String direction;

    // 线条绑定的值
    private String attachValue;
}
