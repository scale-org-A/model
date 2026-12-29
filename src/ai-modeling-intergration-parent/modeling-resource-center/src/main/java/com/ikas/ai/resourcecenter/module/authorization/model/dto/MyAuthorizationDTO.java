package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import com.ikas.dataprovider.model.Page;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class MyAuthorizationDTO extends Page {

    private String userName;

    private Long tenantId;

    private String name;

    private List<String> type;

}
