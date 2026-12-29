package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteFileFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务
 * @author dbh
 */
@Component
@FeignClient(contextId = "remoteFileService", value = ServiceNameConstants.FILE_SERVICE, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteFileFallbackFactory.class)
public interface RemoteFileService {

    /**
     * 分页查询文件列表
     * @return
     */
    @GetMapping("/api/file/list")
    JSONObject list(@RequestParam("file") JSONObject file);


    /**
     * 获取文件详情-根据文件id
     * @return
     */
    @GetMapping("/api/file/get/{id}")
    JSONObject getById(@PathVariable("id") String id);


    /**
     * 上传文件
     * @param file 文件信息
     * @return 结果
     */
    @PostMapping(value = "/api/file/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    JSONObject upload(@RequestPart(value = "file") MultipartFile file, @RequestPart("userName") String userName);

    /**
     * 删除文件-根据文件id
     * @param id
     * @return
     */
    @DeleteMapping("/api/file/delete/{id}")
    JSONObject deleteById(@PathVariable("id") String id);

    /**
     * 删除文件（包含分片与非分片文件）
     * @param fileId
     * @return
     */
    @PostMapping("/api/storage/deleteFile/{fileId}")
    JSONObject deleteFile(@PathVariable("fileId") Long fileId);
}
