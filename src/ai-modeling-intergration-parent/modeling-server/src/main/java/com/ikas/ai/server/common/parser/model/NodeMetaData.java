package com.ikas.ai.server.common.parser.model;

import com.ikas.ai.common.model.base.KeyValue;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 节点元数据
 * @Author: qi.yilai
 * @Date: 2022/8/19 14:55
 * @Version: 1.0.0
 **/
@Data
@Builder
public class NodeMetaData {

    // 客户端id
    private String id;

    // 节点类型
    private Long modelProcNodeTypeId;

    // 类型名称
    private String modelProcNodeTypeName;

    private String name;

    private String description;

    private Integer nodeStatus;

    private Byte cache;

    private List<String> propExpressions;

    private Map<String, String> marks;

    // 输入端口类型
    private Map<String, String> inputPortTypes;

    // 输出端口类型
    private Map<String, String> outputPortTypes;

    // 流程参数端口(只有一个)
    private String inputParamPortType;
}
