package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.model.RelVariableSubject;
import com.ikas.dataprovider.model.params.BaseCreateParam;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class VariableCreateParamDTO extends BaseCreateParam {

    private String orgId;

    private String viewId;

    private String sourceId;

    private String name;

    private String type;

    private String format;

    private String valueType;

    private String label;

    private String defaultValue;

    private Boolean expression;

    private List<RelVariableSubject> relVariableSubjects;

}
