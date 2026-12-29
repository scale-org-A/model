package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class MyAuthorizationRecordsVO implements Serializable {
    //授权范围
    private String authRange;
    //授权时间
    private Date authTime;
}
