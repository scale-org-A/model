package com.ikas.ai.server.module.resource.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DiskRespVO implements Serializable {

    private String store;

    private String storeMax;

    private List<ChartVO> list;
}
