package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteAppService;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @author: xu.yi
 * @create time: 2023/10/18
 * @Description: TODO
 */
@Component
public class RemoteAppFallbackFactory implements FallbackFactory<RemoteAppService> {

    @Override
    public RemoteAppService create(Throwable throwable) {
        return new RemoteAppService() {
            @Override
            public JSONObject queryFlowContentByAppid(Long appId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","查询流程内容失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject totalResource(Long tenantId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","查询CPU内存资源失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject totalDiskCapacity() {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","查询磁盘资源失败:" + throwable.getMessage());
                return jsonObject;
            }
        };
    }
}