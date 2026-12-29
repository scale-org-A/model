package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @desc: 检查测点数据文件是否存在DTO
 * @author: wx
 * @date: 2023/7/7 17:00
 * @version: V1.0
 */
@Getter
@Setter
public class DataPointCheckFileDTO {

    /**
     * 上传记录ID
     */
    @NotNull(message = "上传记录ID不能为空")
    private Long uploadId;

    /**
     * 要检查的文件MD5
     */
    @NotEmpty(message = "文件MD5不能为空")
    private List<String> md5s;

}
