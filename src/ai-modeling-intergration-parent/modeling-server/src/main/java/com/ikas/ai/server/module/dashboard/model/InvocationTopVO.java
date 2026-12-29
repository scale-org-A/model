package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
public class InvocationTopVO implements Serializable {
    //服务名称
    private String serviceName;
    //服务类型
    private String serviceType;
    //发布人
    private String publisher;
    //调用次数
    private Integer count;
    //调用成功率
    private Double rate;

    private Integer success;
}
