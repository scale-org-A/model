package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author hu.bowei@ikasinfo.com
 * @date 2023-02-14- 15:20
 */
@Data
public class ModelProcParamsAddListDTO implements Serializable {
    /**
     * 参数名称
     */
    private String name;
    /**
     * 参数code
     */
    private String column;
    /**
     * 参数值
     */
    private String value;
    /**
     * 参数类型
     */
    private String type;
    /**
     * 参数格式  如果type= timestamp、date
     */
    private String pattern;
    /**
     * 参数说明
     */
    private String desc;
}
