package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ModelComponentVO implements Serializable {

    private Long total;

    private List<ModelComponentChildVO> list;

}
