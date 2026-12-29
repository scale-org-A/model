package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class MeteOptionVO implements Serializable {

    private Long meteId;

    private String meteName;

    private Integer state;

    private Long plantStationUnitId;
}
