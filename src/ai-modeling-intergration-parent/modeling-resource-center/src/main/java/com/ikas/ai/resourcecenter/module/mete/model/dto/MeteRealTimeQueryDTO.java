package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class MeteRealTimeQueryDTO implements Serializable {

    @NotNull(message = "厂站ID必需")
    private Long plantStationId;

    @NotEmpty(message = "测点ID必需")
    private List<Long> meteIds;

}