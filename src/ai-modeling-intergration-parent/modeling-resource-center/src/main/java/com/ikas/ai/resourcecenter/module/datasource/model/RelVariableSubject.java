package com.ikas.ai.resourcecenter.module.datasource.model;

import com.google.common.base.Objects;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

@Data
public class RelVariableSubject extends BaseEntity<String, RelVariableSubject> {
    private String variableId;

    private Long subjectId;

    private String subjectType;

    private String value;

    private Boolean useDefaultValue;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RelVariableSubject that = (RelVariableSubject) o;
        return Objects.equal(variableId, that.variableId) && Objects.equal(subjectId, that.subjectId) && Objects.equal(subjectType, that.subjectType) && Objects.equal(value, that.value) && Objects.equal(useDefaultValue, that.useDefaultValue);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(variableId, subjectId, subjectType, value, useDefaultValue);
    }
}