package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.model.RelVariableSubject;
import com.ikas.dataprovider.model.params.BaseUpdateParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class VariableUpdateParamDTO extends BaseUpdateParam {

    private String viewId;

    private String sourceId;

    private String name;

    private String type;

    private String valueType;

    private String format;

    private String label;

    private String defaultValue;

    private boolean expression;

    private List<RelVariableSubject> relVariableSubjects;

}
