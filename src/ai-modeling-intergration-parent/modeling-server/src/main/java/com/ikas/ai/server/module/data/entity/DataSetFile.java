package com.ikas.ai.server.module.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 数据集分片存储上传详情
 * 
 * @author  hu.bowei
 * @date 2022-09-01 16:39:18
 */
@Data
@TableName("t_data_set_file")
public class DataSetFile implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId
	private Long id;
	/**
	 * 数据集ID
	 */
	private Long dataSetId;
	/**
	 * 工程ID
	 */
	private Long modelProjectId;
	/**
	 * 总文件md5值
	 */
	private String md5;
	/**
	 * 分区文件md5值
	 */
	private String sliceMd5;
	/**
	 * 文件名称
	 */
	private String fileName;
	/**
	 * 文件路径
	 */
	private String filePath;
	/**
	 * 文件上传序号
	 */
	private Integer fileIndex;
	/**
	 * 文件大小
	 */
	private Long fileSize;
	/**
	 * 上传时间
	 */
	private Date uploadTime;

}
