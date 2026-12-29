package com.ikas.ai.server.module.data.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据集表
 */
@Data
public class DataSetJoinStore implements Serializable {
	private static final long serialVersionUID = 1L;

    
    /**
     * 
     */
    private Long id;

    /**
     * 数据集名称
     */
    private String name;
    
    /**
     * 数0-文件数据 1-外部数据
     */
    private Integer type;

    /**
     * 工程ID
     */
    private Long modelProjectId;

    /**
     * 数据集名称
     */
    private String collection;

    /**
     * 分布式数据集
     */
    private String distributeCollection;
}
