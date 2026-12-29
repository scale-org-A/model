package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteTenantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RemoteTenantFallbackFactory implements FallbackFactory<RemoteTenantService> {

    @Override
    public RemoteTenantService create(Throwable throwable) {

        return new RemoteTenantService() {
            @Override
            public JSONObject list(Long tenantId, String configType) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取配置失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject listAll(String configType) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取配置失败:" + throwable.getMessage());
                return jsonObject;
            }
        };

    }
}
