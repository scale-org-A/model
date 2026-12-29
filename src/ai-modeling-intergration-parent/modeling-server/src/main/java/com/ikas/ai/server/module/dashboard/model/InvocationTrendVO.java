package com.ikas.ai.server.module.dashboard.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Builder
@Accessors(chain = true)
public class InvocationTrendVO implements Serializable {

    private String date;

    private Long count;

}
