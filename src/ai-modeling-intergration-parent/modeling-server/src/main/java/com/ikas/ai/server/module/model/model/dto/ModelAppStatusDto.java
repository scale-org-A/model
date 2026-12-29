package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @Description: app应用状态
 * @Author: qi.yilai
 * @Date: 2023/8/24 11:28
 * @Version: 1.0.0
 **/
@Data
public class ModelAppStatusDto {

    private Long id;

    /**
     * 运行状态 1: 未运行 2: 运行中 3: 运行成功 4: 运行失败
     */
    private Integer status;

    /**
     * 是否启用 默认为0 0未启动 1已启动
     */
    private Integer enabled;
}
