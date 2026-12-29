package com.ikas.ai.server.module.project.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户管理、参与的工程
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-11-04 09:35:30
 */
@Data
@TableName("t_model_proc_user")
public class ModelProcUser implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 建模工程id
	 */
	private Long modelProjectId;
	/**
	 * 用户ID
	 */
	private Long userId;
	/**
	 * 1是管理权限  2是使用权限 3是只读权限
	 */
	private Integer type;
	/**
	 * 
	 */
	private Date createTime;
	/**
	 * 
	 */
	private Date updateTime;
	/**
	 * 
	 */
	private String creator;

}
