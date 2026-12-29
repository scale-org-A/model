package com.ikas.ai.resourcecenter.module.template.model.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author li.hexian
 */
@Accessors(chain = true)
@Data
public class SerializeEnumDto {
    String description;
    Integer number;
}
