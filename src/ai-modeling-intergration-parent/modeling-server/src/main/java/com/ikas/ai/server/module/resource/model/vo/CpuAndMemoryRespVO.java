package com.ikas.ai.server.module.resource.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class CpuAndMemoryRespVO implements Serializable {

    private String cpuNum;

    private String memory;

    private String cpuNumMax;

    private String memoryMax;

    private List<ChartVO> list;

}
