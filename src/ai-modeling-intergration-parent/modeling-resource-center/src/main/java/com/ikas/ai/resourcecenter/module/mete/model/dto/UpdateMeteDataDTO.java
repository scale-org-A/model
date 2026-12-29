package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;


@Data
public class UpdateMeteDataDTO {

    private Long id;

    private String name;

    private Long plantStationId;

    private Long tenantId;
}
