package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class DataAccessVO implements Serializable {

    private String dataType;

    private String dataTypeName;

    private Long dataTotal;

    private List<DataAccessChildVO> list;

}
