package com.ikas.ai.server.module.flow.model;

import com.ikas.ai.server.module.flow.enums.HandleType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class ReSaveParam implements Serializable {

    @NotNull(message = "参数必填")
    private Boolean isLocalSource;
    @NotNull(message = "项目ID不能必填")
    private Long modelProjectId;
    @NotBlank(message = "数据集名称必填")
    private String datasetName;
    @NotNull(message = "处理类型必填")
    private HandleType handleType;
    @NotBlank(message = "数据集ID必填")
    private String dataSetId;
    //表名
    private String tableName;

    private List<Map<String,Object>> map;

}
