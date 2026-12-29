package com.ikas.ai.server.module.data.dto.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 数据集列表DTO
 */
@Data
public class DataSetTreeRespDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	private Integer type;
	private List<DataSetRespDTO> list;
}