package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class MeteAnalysisSchemeDTO implements Serializable {

    private Long id;
    @NotNull(message = "统计类型必需")
    private Integer analysisType;
    @NotBlank(message = "方案名称必需")
    private String name;
    //@NotEmpty(message = "X轴数据必需")
    private List<String> columnX;
    @NotEmpty(message = "Y轴数据必需")
    private List<String> columnY;
    @NotNull(message = "厂站ID必需")
    private Long plantStationId;
    // 新增树形结构字段
    private Long parentId = 0L;   // 默认根目录
    private Integer nodeType; // 0-文件夹，1-对比方案
    private String path;          // 树路径

}
