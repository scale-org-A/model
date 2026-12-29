package com.ikas.ai.common.dataprovider.model;

import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@ToString
public class DataProviderSource implements Serializable {

    private String sourceId;

    private String type;

    private String subType;

    private String name;

    private Map<String, Object> properties;

    private List<ScriptVariable> variables;

}