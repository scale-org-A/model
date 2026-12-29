package com.ikas.ai.server.module.data.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据集列表DTO
 */
@Data
public class DataSetListRespDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;
	private String name;
	private Integer type;
	// 0未保存 1保存成功 2保存失败 3同步中
	private Integer status;
	private String tableName;
	//当状态为2的时候展示错误信息
	private String errMsg;
}