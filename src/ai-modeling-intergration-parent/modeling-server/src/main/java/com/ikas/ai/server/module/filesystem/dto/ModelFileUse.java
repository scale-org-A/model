package com.ikas.ai.server.module.filesystem.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 模型文件使用
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-01 14:58:38
 */
@Data
@TableName("t_model_file_use")
public class ModelFileUse implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 文件名
	 */
	private String fileName;
	/**
	 * 文件路径
	 */
	private String filePath;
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
	 * t_model_file表id
	 */
	private Long modelId;
	/**
	 * 
	 */
	private Date createTime;
	/**
	 * 
	 */
	private Date updateTime;

}
