package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


//子对象
@Data
public class MeteAnalysisChild implements Serializable {
    //机组id
    @NotNull(message = "机组ID必需")
    private Long plantUnitId;
    //机组名称
    @NotBlank(message = "机组名称必需")
    private String plantUnitName;
    //开始时间
    @NotBlank(message = "开始时间必需")
    private String startTime;
    //结束时间
    @NotBlank(message = "结束时间必需")
    private String endTime;
    //机组编号
    @NotNull(message = "编号必需")
    private Integer unitNo;
}