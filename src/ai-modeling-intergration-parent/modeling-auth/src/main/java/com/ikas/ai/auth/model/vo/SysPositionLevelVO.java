package com.ikas.ai.auth.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class SysPositionLevelVO implements Serializable {

    private String id;

    private String name;

    private Boolean disabled = false;

    private List<SysPositionLevelVO> children;

}
