package com.ikas.ai.common.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author li.hexian
 */
@Data
public class TemplateNodeDto implements Serializable {
    Integer id;
    String description;
    String functionDesc;
    String typeName;
}
