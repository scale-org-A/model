package com.ikas.ai.auth.model.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class SysTenantResourceDTO implements Serializable {

    @NotNull(message = "租户ID必填")
    private Long tenantId;
    //租户本身配置信息
    @NotNull(message = "租户配置必填")
    private Config config;
    //应用配置信息
    @NotEmpty(message = "应用配置必填")
    private List<Config> list;

    @Data
    public class Config{
        //配置类型，self:租户本身，app:应用
        private String configType;
        //配置信息
        private JSONObject configJson;
    }

}
