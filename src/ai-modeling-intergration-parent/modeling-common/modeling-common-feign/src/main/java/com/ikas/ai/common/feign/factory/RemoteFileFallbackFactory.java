package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务降级处理
 * @author dbh
 */
@Component
public class RemoteFileFallbackFactory implements FallbackFactory<RemoteFileService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteFileFallbackFactory.class);

    @Override
    public RemoteFileService create(Throwable throwable) {
        log.error("文件服务调用失败:{}", throwable.getMessage());
        return new RemoteFileService() {
            @Override
            public JSONObject list(JSONObject file) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","上传获取失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getById(String id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","上传获取失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject upload(MultipartFile file,String userName) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","上传文件失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject deleteById(String id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","上传删除失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject deleteFile(Long fileId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","删除文件失败:" + throwable.getMessage());
                return jsonObject;
            }
        };
    }
}
