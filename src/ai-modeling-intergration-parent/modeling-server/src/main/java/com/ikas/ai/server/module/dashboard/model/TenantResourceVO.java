package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class TenantResourceVO implements Serializable {

    private Integer cpuMax;

    private Integer cpuNum;

    private Long memorymax;

    private Long memoryNum;

    private Double diskMax;

    private Double diskNum;

    //总数
    private Object total;

    private String unit;

    private List<ResourceChildVO> list;

}
