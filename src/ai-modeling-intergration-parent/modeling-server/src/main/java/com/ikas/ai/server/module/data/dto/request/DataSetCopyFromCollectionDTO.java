package com.ikas.ai.server.module.data.dto.request;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Description: 复制collection保存为数据集
 * @Author: qi.yilai
 * @Date: 2022/9/16 17:31
 * @Version: 1.0.0
 **/
@Data
public class DataSetCopyFromCollectionDTO {

    @NotNull(message = "项目ID不能为空")
    private Long modelProjectId;

    private String collectionName;

    @NotNull(message = "数据集名称不能为空")
    private String datasetName;

    private String createName;

    private Long tenantId;
}
