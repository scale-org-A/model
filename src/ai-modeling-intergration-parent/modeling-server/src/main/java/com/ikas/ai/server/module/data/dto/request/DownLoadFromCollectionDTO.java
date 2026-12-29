package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Description: 下载数据集到cvs文件
 * @Author: hu.bowei
 * @Date: 2022-11-10 10:46:54
 * @Version: 1.0.0
 **/
@Data
public class DownLoadFromCollectionDTO {

    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;


    @NotNull(message = "数据集名称不能为空")
    private String collectionName;

    @NotNull(message = "下载文件名不能为空")
    private String datasetName;

    private String createName;
}
