package com.ikas.ai.server.module.data.dto;


import lombok.Data;

/**
 * @author: wang.qining
 * @date: 2025/5/26 16:10
 */
@Data
public class DataSetDetailsDTO {
    private Long id;
    /**
     * 数据集名称
     */
    private String name;
    /**
     * 对应clickhouse表名
     */
    private String tableName;
    /**
     * 数据集类型
     * 0：文本数据集
     * 1：离线数据集
     * 2：存档数据集
     */
    private Integer type;
}
