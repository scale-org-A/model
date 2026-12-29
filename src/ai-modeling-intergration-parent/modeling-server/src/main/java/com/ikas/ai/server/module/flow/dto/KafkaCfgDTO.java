package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

/**
 * @Description: kafka链接配置
 * @Author: qi.yilai
 * @Date: 2022/11/3 11:26
 * @Version: 1.0.0
 **/
@Data
public class KafkaCfgDTO {

    private String kafkaHost;

    private String kafkaTopic;

    private String kafkaGroup;

    private Integer kafkaConnectTimeout;

    private Integer readType;

    private Integer partionNumber;

    private Integer partionOffset;

    private String timestampOffset;
}
