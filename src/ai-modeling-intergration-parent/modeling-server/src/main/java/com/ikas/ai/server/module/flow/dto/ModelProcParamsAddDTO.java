package com.ikas.ai.server.module.flow.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author hu.bowei@ikasinfo.com
 * @date 2023-02-14- 15:20
 */
@Data
public class ModelProcParamsAddDTO implements Serializable {

    /**
     * 流程id
     */
    private Long modelProcDefId;

    private List<ModelProcParamsAddListDTO> list;
}
