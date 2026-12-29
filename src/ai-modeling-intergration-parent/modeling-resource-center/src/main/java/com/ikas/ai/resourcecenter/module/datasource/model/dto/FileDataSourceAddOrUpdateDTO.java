package com.ikas.ai.resourcecenter.module.datasource.model.dto;


import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class FileDataSourceAddOrUpdateDTO  implements Serializable {

    //数据id
    private Long id;

    /**
     * 数据源名称
     */
    @NotBlank(message = "数据源名称不能为空")
    private String name;

    @Min(value = 0, message = "使用状态错误：1启用,0禁用")
    @Max(value = 1, message = "使用状态错误：1启用,0禁用")
    @NotNull(message = "使用状态不能为空")
    private Integer useState;

    @NotBlank(message = "文件bucket不能为空")
    private String bucket;

    @NotBlank(message = "文件md5不能为空")
    private String md5;

    @NotBlank(message = "文件对象不能为空")
    private String objectName;

    @NotBlank(message = "文件后缀不能为空")
    private String ext;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 需要存入clickhouse的表名：文件类型必须是csv或者xlsx
     */
    private String tableName;
}
