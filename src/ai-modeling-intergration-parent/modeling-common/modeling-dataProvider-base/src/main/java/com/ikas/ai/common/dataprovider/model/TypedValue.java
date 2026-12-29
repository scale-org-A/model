package com.ikas.ai.common.dataprovider.model;

import com.ikas.ai.common.dataprovider.enums.ValueType;
import lombok.Data;

import java.io.Serializable;

@Data
public class TypedValue implements Serializable {

    protected ValueType valueType;

}
