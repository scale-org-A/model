package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DataAccessChildVO implements Serializable {

    private String type;

    private String statusName;

    private Long count;

    private String label;
}
