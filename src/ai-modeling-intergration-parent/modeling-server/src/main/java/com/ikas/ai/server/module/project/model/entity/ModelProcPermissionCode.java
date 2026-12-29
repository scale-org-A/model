package com.ikas.ai.server.module.project.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 参与的工程只读权限配置
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-11-08 12:07:25
 */
@Data
@TableName("t_model_proc_permission_code")
public class ModelProcPermissionCode implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId
	private Long id;
	/**
	 * 权限code编码
	 */
	private String code;
	/**
	 * 操作权限名
	 */
	private String name;

}
