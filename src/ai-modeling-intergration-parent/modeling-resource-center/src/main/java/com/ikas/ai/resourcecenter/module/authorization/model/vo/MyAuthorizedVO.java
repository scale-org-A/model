package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class MyAuthorizedVO implements Serializable {

    private Long objectId;

    private String name;

    private String type;

    private String typeCN;
    //授权人姓名
    private String author;

    private Date authTime;
}
