package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @desc: 文件数据源DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DirDataSourceDTO extends DataSourceDTO<Object> {

    /**
     * 文件流
     */
    @NotEmpty(message = "文件不能为空")
    private MultipartFile[] filePart;

    /**
     * 是否合并文件：1表示合并
     */
    @NotNull(message = "是否合并文件不能为空")
    private Integer merge;

    /**
     * 合并方式：
     * 1：将所有文件的所有列合并在一起
     * 2：文件只有两列（time, value）,取一个文件time列作为第一列，value为其他列（文件名作为第一行对应列的标题）
     */
    private Integer mergeType = 1;

    /**
     * 是否上传合并后的文件
     */
    private Integer uploadMergeFile = 1;

    /**
     * 是否上传原始文件
     */
    private Integer uploadOriginalFile = 1;

    /**
     * 需要存入clickhouse的表名
     */
    private String tableName;

    /**
     * 去除重复列
     * mergeType不为1时，用于去除重复的标题对应列
     */
    private Integer distinct = 0;

    /**
     * 合并文件总大小
     */
    private Long fileSize;
}
