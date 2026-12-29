package com.ikas.ai.server.module.model.model.dto;

import lombok.Data;

/**
 * @author hu.bowei@ikasinfo.com
 * @date 2023-02-17- 10:35
 */
@Data
public class NodeConfigParamValueVO {

    private String column;
    private String type;
    private String pattern;
    private String default_value;
    private String desc;
}
