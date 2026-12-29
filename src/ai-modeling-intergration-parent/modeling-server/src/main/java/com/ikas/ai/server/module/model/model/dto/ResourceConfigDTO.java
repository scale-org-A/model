package com.ikas.ai.server.module.model.model.dto;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.server.module.model.model.entity.SysTenantResource;
import lombok.Data;

import java.util.List;

/**
 * @Description: 资源配置
 * @Author: qi.yilai
 * @Date: 2023/10/18 11:46
 * @Version: 1.0.0
 **/
@Data
public class ResourceConfigDTO {

    private List<SysTenantResource> tenantResources;

    private JSONObject lightResources;

    private JSONArray supportModes;
}
