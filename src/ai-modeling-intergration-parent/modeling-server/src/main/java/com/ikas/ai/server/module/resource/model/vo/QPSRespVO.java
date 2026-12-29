package com.ikas.ai.server.module.resource.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class QPSRespVO implements Serializable {

    private Integer qps;

    private String qpsMax;

    private List<ChartVO> list;
}
