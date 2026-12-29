package com.ikas.ai.server.module.data.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.util.Date;

/**
 * 数据集表
 */
@Data
@TableName("t_data_set")
public class DataSet extends Model<DataSet> {
	private static final long serialVersionUID = 1L;

    
    /**
     * 
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;


    private String fileName;

    /**
     * 数据集文件地址
     */
    private String filePath;

    /**
     * 文件类型
     */
    private String fileType;

    /**
     * 数据集名称
     */
    private String name;
    
    /**
     * 数0-文件数据 1-外部数据
     */
    private Integer type;

    /**
     * 文件MD5值
     */
    private String md5;

    /**
     * 分片数量
     */
    private Integer sliceCount;

    /**
     * 工程ID
     */
    private Long modelProjectId;

    /**
     * 描述信息
     */
    private String description;
    /**
     * 保存失败的错误信息
     */
    private String errMsg;
    /**
     * 创建人
     */
    private String creator;

    /**
     * 租户
     */
    private Long tenantId;

    private Date createTime;

    private Date updateTime;

    /**
     * 0未保存 1保存成功 2保存失败 3同步中
     */
    private Integer status;

}
