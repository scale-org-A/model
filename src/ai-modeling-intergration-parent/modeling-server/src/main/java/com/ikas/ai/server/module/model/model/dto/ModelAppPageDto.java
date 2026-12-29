package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2023/10/26 16:58
 */
@Data
public class ModelAppPageDto {
    private String name;
    private Integer type;
    private Integer pageNum;
    private Integer pageSize;
}
