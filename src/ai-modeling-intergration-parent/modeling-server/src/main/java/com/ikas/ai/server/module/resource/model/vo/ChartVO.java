package com.ikas.ai.server.module.resource.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ChartVO implements Serializable {

    private String x;

    private Long projectId;

    private List<ChartChildVO> childList;

}
