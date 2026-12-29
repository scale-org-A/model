package com.ikas.ai.server.common.parser.model;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * @Description: 算法节点配合
 * @Author: qi.yilai
 * @Date: 2022/8/19 15:00
 * @Version: 1.0.0
 **/
@Data
@Builder
public class NodeConfigMetaData {

    // 客户端的id
    private String nodeId;

    private String paramName;

    private Long paramIndex;

    private String paramValue;
}
