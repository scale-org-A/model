package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class DataBaseAuthorizationVO implements Serializable {

    //数据源id
    private Long objectId;
    //数据库名称
    private String databaseName;
    //所选表集合
    //private List<String> tableList;

}
