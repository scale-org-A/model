package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class ResourceUseTopVO implements Serializable {

    private String type;

    private String maxNum;

    private Double total;

    private String unit;

    private List<ResourceUseChild> list;

}
