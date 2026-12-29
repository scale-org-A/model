package com.ikas.ai.server.module.data.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据集列表DTO
 */
@Data
public class DataSetRespDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;
	private String name;
	private String tableName;
}