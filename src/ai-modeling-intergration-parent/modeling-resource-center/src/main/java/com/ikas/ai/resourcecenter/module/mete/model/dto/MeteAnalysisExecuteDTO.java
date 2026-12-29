package com.ikas.ai.resourcecenter.module.mete.model.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class MeteAnalysisExecuteDTO implements Serializable {

    @NotNull(message = "厂站ID必填")
    private Long plantStationId;
    @NotNull(message = "统计类型必需")
    private Integer analysisType = 0;
    //@NotNull(message = "X轴必填")
    private Long columnX;
    @NotNull(message = "Y轴必填")
    private Long columnY;
    @Valid
    @NotEmpty(message = "请选择机组信息")
    private List<MeteAnalysisChild> list;
    //采样间隔-单位秒
    private Integer intervalTime = 10;
    //采样倍数
    private Float intervalNum = 0.5f;

}
