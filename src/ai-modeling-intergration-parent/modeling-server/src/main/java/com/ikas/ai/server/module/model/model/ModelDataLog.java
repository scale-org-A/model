package com.ikas.ai.server.module.model.model;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
@Data
@Accessors(chain = true)
public class ModelDataLog {
    Date createTime;
    Long nodeId;
    Long flowId;
    String instanceId;
    String label;
    String content;
    String columnType;
}
