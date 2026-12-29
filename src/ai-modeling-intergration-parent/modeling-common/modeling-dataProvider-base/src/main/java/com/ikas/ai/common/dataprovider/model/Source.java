package com.ikas.ai.common.dataprovider.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

@Builder
@Data
@Accessors(chain = true)
public class Source {

    private String name;

    private String config;

    private String type;

    private String orgId;

    private String parentId;

    private Boolean isFolder;

    private Double index;

    private Byte status;

}