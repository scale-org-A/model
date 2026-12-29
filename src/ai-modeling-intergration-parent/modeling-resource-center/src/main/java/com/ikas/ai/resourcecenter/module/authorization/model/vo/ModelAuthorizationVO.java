package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class ModelAuthorizationVO implements Serializable {
    //模型id
    private Long modelId;
    //模型名称
    private String modelName;

}
