package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteModelFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Classname RemoteModelService
 * @Description 模型服务
 * @Version 1.0.0
 * @Date 2023/7/15 16:22
 * @Created by chen.junhong
 */
@Component
@FeignClient(contextId = "remoteModelService", value = ServiceNameConstants.MODELING_SERVICE, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteModelFallbackFactory.class)
public interface RemoteModelService {

    /**
     * 上传文件
     * @param file 文件信息
     * @return 结果
     */
    @PostMapping(value = "/modelmarket/uploadModelFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    JSONObject uploadModelFile(@RequestPart(value = "file") MultipartFile file);

    /**
     * 下载模型
     * @param fileId 文件信息
     * @return 结果
     */
    @GetMapping(value = "/modelmarket/downLoadModelLibrary", consumes = MediaType.APPLICATION_PROBLEM_JSON_VALUE)
    feign.Response downLoadModelLibrary(@RequestParam("fileId") Long fileId);

    /**
     * 下载模型 zip 打包文件
     * @param fileId 文件信息
     * @return 结果
     */
    @GetMapping(value = "/modelmarket/downLoadModelLibraryZip", consumes = MediaType.APPLICATION_PROBLEM_JSON_VALUE)
    feign.Response downLoadModelLibraryZip(@RequestParam("fileId") Long fileId);

    /**
     * 下载模型
     * @param modelFileId 模型文件id
     * @return 结果
     */
    @DeleteMapping(value = "/modelmarket/deleteModelFile")
    JSONObject deleteModelFile(@RequestParam("modelFileId") Long modelFileId);

}
