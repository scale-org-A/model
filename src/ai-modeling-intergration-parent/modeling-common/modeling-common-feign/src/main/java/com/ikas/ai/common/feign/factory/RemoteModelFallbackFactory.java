package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteModelService;
import feign.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;


@Component
public class RemoteModelFallbackFactory implements FallbackFactory<RemoteModelService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteModelFallbackFactory.class);

    @Override
    public RemoteModelService create(Throwable throwable) {
        log.error("模型集市调用失败:{}", throwable.getMessage());
        return new RemoteModelService() {
            @Override
            public JSONObject uploadModelFile(MultipartFile file) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","ModelFile创建失败" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public Response downLoadModelLibrary(Long fileId) {
                return null;
            }

            @Override
            public JSONObject deleteModelFile(Long modelFileId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","ModelFile 删除失败" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public Response downLoadModelLibraryZip(Long fileId) {
                return null;
            }
        };
    }
}
