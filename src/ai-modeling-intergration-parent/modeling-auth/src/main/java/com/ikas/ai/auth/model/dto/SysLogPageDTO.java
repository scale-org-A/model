package com.ikas.ai.auth.model.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysLogPageDTO implements Serializable {

    private String title;

    private String function;

    private String operationName;

    private String operationUsername;

    private String startTime;

    private String endTime;

    private String sortType;

}
