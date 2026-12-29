package com.ikas.ai.server.module.model.model.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @author tang.xuandong
 * @version 1.0.0
 * @date 2023/8/8 17:02
 */
@Getter
@Setter
public class ModelAppConfig {

    /**
     * 主键
     */
    private Long id;

    /**
     * 资源配置json
     */
    private String configJson;

    /**
     * 选择模式
     */
    private String mode;

    /**
     * 计算类型
     */
    private String calcType;
}
