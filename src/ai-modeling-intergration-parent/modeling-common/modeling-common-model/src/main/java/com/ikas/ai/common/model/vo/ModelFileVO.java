package com.ikas.ai.common.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class ModelFileVO {

	/**
	 * 文件夹
	 */
	private String folderName;
	/**
	 * 文件名
	 */
	private String fileName;

	/**
	 * 上次的真实文件名
	 */
	private String realName;
	/**
	 * 文件路径
	 */
	private String filePath;
	/**
	 * 1=上传 2=流程产生
	 */
	private Integer type;
	/**
	 * 所属建模工程id
	 */
	private Long modelProjectId;
	/**
	 * 模型流程id
	 */
	private Long modelProcDefId;
	/**
	 * 流程实例id
	 */
	private Long modelProcInstanceId;
	/**
	 * 流程节点id
	 */
	private Long modelProcNodeId;
	/**
	 * t_model模型表id
	 */
	private Long modelId;

	protected Long tenantId;

}
