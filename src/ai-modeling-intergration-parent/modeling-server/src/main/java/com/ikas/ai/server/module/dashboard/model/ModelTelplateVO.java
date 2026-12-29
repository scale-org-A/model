package com.ikas.ai.server.module.dashboard.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ModelTelplateVO implements Serializable {
    //总数
    private Long total;

    private List<ModelTelplateChild> list;

}
