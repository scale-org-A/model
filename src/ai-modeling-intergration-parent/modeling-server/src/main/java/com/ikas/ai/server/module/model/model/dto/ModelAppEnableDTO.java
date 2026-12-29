package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 模型应用启动/停止
 */
@Data
public class ModelAppEnableDTO implements Serializable {

    /**
     * 是否启用 默认为0 0未启动 1已启动
     */
    private Integer enabled;

    private List<ModelAppConfig> modelAppConfig;
}