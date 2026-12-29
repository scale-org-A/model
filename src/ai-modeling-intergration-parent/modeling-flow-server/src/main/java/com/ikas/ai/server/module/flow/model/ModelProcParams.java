package com.ikas.ai.server.module.flow.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 建模流程参数
 * 
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2023-02-14 15:10:23
 */
@Data
@TableName("t_model_proc_params")
public class ModelProcParams implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	@TableId(type = IdType.ASSIGN_ID)
	private Long id;
	/**
	 * 流程id
	 */
	private Long modelProcDefId;
	/**
	 * 参数名称
	 */
	@TableField("`name`")
	private String name;
	/**
	 * 参数code
	 */
	@TableField("`column`")
	private String column;
	/**
	 * 参数值
	 */
	@TableField("`value`")
	private String value;
	/**
	 * 参数说明
	 */
	@TableField("`desc`")
	private String desc;
	/**
	 * 参数类型
	 */
	@TableField("`type`")
	private String type;
	/**
	 * 参数格式  如果type= timestamp、date
	 */
	@TableField("`pattern`")
	private String pattern;
	/**
	 * 创建时间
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
