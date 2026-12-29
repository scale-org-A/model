package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 模型文件库
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-12-12 17:47:23
 */
@Data
@TableName("t_model_file")
public class ModelFile implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;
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
	/**
	 * 
	 */
	private Date createTime;
	/**
	 * 
	 */
	private Date updateTime;

}
