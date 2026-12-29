package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResultSourceVO implements Serializable {

    private String sourceName;

    private Long sourceCount;
}
