package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import com.ikas.dataprovider.model.Page;
import lombok.Data;

import java.util.List;

@Data
public class MyAuthorizedDTO extends Page{

    private String name;

    private List<String> type;

    private String userName;

    private Long tenantId;

    private Long userId;

    private List<Long> groupIds;

    private List<Long> roleIds;

}
