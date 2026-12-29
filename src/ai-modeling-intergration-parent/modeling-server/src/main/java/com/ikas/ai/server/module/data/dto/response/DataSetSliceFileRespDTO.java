package com.ikas.ai.server.module.data.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据分片列表DTO
 */
@Data
public class DataSetSliceFileRespDTO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 文件md5值
	 */
	private String md5;
	/**
	 * 文件名称
	 */
	private String fileName;
	/**
	 * 文件上传序号
	 */
	private Integer fileIndex;
	/**
	 * 文件大小
	 */
	private Long fileSize;
	/**
	 * 数据集ID
	 */
	private Long dataSetId;
}