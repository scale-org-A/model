package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelComponentChildVO implements Serializable {

    private String name;

    private Long count;

}
