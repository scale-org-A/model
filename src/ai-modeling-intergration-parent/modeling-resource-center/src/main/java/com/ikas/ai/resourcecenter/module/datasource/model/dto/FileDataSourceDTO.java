package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.config.basic.AddGroup;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;

/**
 * @desc: 文件数据源DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class FileDataSourceDTO extends DataSourceDTO<Object> {

    /**
     * 文件流
     */
    @NotNull(groups= {AddGroup.class}, message = "文件不能为空")
    private MultipartFile filePart;

    /**
     * 需要存入clickhouse的表名：文件类型必须是csv或者xlsx
     */
    private String tableName;

}
