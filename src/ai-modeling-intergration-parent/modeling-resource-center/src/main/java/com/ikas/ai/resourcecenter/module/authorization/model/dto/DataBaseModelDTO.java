package com.ikas.ai.resourcecenter.module.authorization.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DataBaseModelDTO implements Serializable {

    //数据库名称
    private String databaseName;
    //所选表集合
    private List<TableAuth> tableList;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class TableAuth {

        //表
        private String tableName;

        //是否是公共授权
        private Boolean isPublic;

        //授权对象集合
        private List<AuthorizationReqDTO> list;
    }
}
