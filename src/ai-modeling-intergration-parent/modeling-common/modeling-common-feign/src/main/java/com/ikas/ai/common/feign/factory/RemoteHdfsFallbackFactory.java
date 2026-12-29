package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteHdfsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RemoteHdfsFallbackFactory implements FallbackFactory<RemoteHdfsService> {

    @Override
    public RemoteHdfsService create(Throwable throwable) {
        log.error("HDFS文件服务调用失败:{}", throwable.getMessage());
        return new RemoteHdfsService() {

            @Override
            public JSONObject initModelLibraryPath(Long tenantId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg", "初始化路径失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject deleteModelLibraryPath(Long tenantId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg", "删除路径失败:" + throwable.getMessage());
                return jsonObject;
            }
        };

    }
}
