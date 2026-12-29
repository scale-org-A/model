package com.ikas.ai.server.common.enums;

/**
 * @Description: 节点类型
 * @Author: qi.yilai
 * @Date: 2022/8/10 16:55
 * @Version: 1.0.0
 **/
public enum NodeTypeEnum {

    READ_DATA(1,"read_data", "静态数据输入"),

    KAFKA_INPUT(25,"kafka_input", "kafka输入"),

    KAFKA_OUTPUT(26,"kafka_out", "kafka输出"),

    SUB_FLOW(44, "sub_flow", "子流程"),

    FOR_CYCLE(135,"for_cycle", "计数循环"),

    WHILE_CYCLE(136,"while_cycle", "条件循环"),

    GROUP_CYCLE(135,"group_cycle", "分组循环"),

    PARTITION_CYCLE(136,"partition_cycle", "分块循环"),
    ;

    private int id;

    private String code;

    private String nodeName;

    NodeTypeEnum(int id, String code, String nodeName) {
        this.id = id;
        this.code = code;
        this.nodeName = nodeName;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNodeName() {
        return nodeName;
    }

    public void setNodeName(String nodeName) {
        this.nodeName = nodeName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public static NodeTypeEnum of(String nodeTypeCode) {
        for (NodeTypeEnum nodeTypeEnum : NodeTypeEnum.values()) {
            if (nodeTypeEnum.getCode().equals(nodeTypeCode)) {
                return nodeTypeEnum;
            }
        }
        return null;
    }
}
