package com.ikas.ai.server.module.data.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
/**
 * 数据集表
 */
@Data
public class DataSetDTO  implements Serializable {
	private static final long serialVersionUID = 1L;

	private Long id;

	private String dataFile;

	private String name;

	private String type;

	private Long modelProjectId;

	private Long datasourceConfigId;

	private Date createTime;

	private Date updateTime;

	private String creator;

}
