package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import com.ikas.ai.common.model.base.KeyValue;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@Accessors(chain = true)
public class DataBaseAuthDetailVO implements Serializable {

    private String databaseName;
    //已授权对象
    private Map<String, ChildDetail> listMap;


    @Data
    public class ChildDetail {
        //授权为公共
        private Boolean isPublic;
        //授权对象
        private Map<String,List<KeyValue>> map;
    }
}
