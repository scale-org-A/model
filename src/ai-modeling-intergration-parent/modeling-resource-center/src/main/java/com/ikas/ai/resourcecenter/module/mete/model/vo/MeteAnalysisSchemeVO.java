package com.ikas.ai.resourcecenter.module.mete.model.vo;

import com.ikas.ai.common.model.base.KeyValue;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class MeteAnalysisSchemeVO implements Serializable {

    private Long id;
    private String name;
    private Integer analysisType = 0;
    private List<KeyValue> columnXList;
    //y轴对应的名称
    private List<KeyValue> columnYList;
    private String createBy;
    private Date createTime;
}
