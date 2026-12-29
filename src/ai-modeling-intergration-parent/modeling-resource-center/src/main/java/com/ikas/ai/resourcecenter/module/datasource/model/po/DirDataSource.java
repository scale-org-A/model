package com.ikas.ai.resourcecenter.module.datasource.model.po;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/8 14:00
 * @version: V1.0
 */
@Getter
@Setter
public class DirDataSource {

    /**
     * 需要存入clickhouse的表名
     */
    private String localTableName;

    /**
     * 需要存入clickhouse的表名
     */
    private String clusterTableName;

    /**
     * 文件路径前缀：minio对应bucket
     */
    private String pathPrefix;

    /**
     * 是否合并文件
     */
    private int merge;

    /**
     * 合并方式：
     * 1：将所有文件的所有列合并在一起
     * 2：文件只有两列（time, value）,取一个文件time列作为第一列，value为其他列（文件名作为第一行对应列的标题）
     */
    private Integer mergeType;

    /**
     * 合并后文件objectName
     */
    private String mergeFileObject;

    /**
     * 去除重复列
     * mergeType不为1时，用于去除重复的标题对应列
     */
    private Integer distinct;

    /**
     * 文件上传路径：minio对应object
     */
    private String dirPath;

    /**
     * 文件上传路径：minio对应object
     */
    private String[] files;

    /**
     * 返回文件名称
     */
    private String[] fileNames;

    /**
     * 文件类型
     */
    private List<String> fileTypes;

}
