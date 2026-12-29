package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class DirDataSourceAddOrUpdateDTO extends DataSourceDTO<Object> implements Serializable {
    /**
     * 文件流
     */
    @NotEmpty(message = "文件不能为空")
    private List<MinioObject> listObject;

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
     * 需要存入clickhouse的表名
     */
    private String tableName;

    /**
     * 去除重复列
     * mergeType不为1时，用于去除重复的标题对应列
     */
    private Integer distinct = 0;

    /**
     * 目录文件格式
     */
    @NotBlank(message = "目录文件格式必填")
    private String dirExtType;

    @Data
    @Validated
    public class MinioObject {

        @NotBlank(message = "存储bucket必填")
        private String bucket;
        @NotBlank(message = "文件md5必填")
        private String md5;
        @NotBlank(message = "文件对象必填")
        private String objectName;
        @NotBlank(message = "文件后缀必填")
        private String ext;

    }
}
