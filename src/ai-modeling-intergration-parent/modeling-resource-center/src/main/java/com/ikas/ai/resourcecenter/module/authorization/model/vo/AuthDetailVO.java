package com.ikas.ai.resourcecenter.module.authorization.model.vo;

import com.ikas.ai.common.model.base.KeyValue;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@Builder
@Accessors(chain = true)
public class AuthDetailVO implements Serializable {

    //授权为公共
    private Boolean isPublic;
    //已选择的授权对象
    private Map<String, Set<KeyValue<String,Object>>> listMap;

}
