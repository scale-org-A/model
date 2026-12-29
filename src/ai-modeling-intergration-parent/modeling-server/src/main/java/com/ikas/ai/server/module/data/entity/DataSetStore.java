package com.ikas.ai.server.module.data.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
/**
 * 数据集表
 */
@Data
@TableName("t_data_set_store")
public class DataSetStore extends Model<DataSetStore> {
	private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    private Long dataSetId;

    /**
     * 数据库名称
     */
    private String dataBase;

    /**
     * 数据集名称
     */
    private String collection;

    /**
     * 分布式数据集
     */
    private String distributeCollection;

    /**
     * 列名
     */
    private String columns;

    /**
     * 数据集总数
     */
    private Long total;

    //0 正在进行 1成功
    private int status;
}
