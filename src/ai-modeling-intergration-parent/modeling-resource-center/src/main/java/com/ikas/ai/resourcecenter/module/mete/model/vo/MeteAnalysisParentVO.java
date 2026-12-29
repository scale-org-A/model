package com.ikas.ai.resourcecenter.module.mete.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class MeteAnalysisParentVO implements Serializable {
    //最小值
    private Double minValue;
    //最大值
    private Double maxValue;
    //结果
    private List<MeteAnalysisExecuteVO> list;
}
