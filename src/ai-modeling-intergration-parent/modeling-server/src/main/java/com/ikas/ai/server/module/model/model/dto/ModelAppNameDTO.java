package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @Description: 应用名称DTO
 * @Author: qi.yilai
 * @Date: 2024/5/31 16:49
 * @Version: 1.0.0
 **/
@Data
public class ModelAppNameDTO {

    private Long id;

    private String name;

    private Integer appType;
}
