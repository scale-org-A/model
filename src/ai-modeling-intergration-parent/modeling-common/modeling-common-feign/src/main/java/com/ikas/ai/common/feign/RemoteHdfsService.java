package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteHdfsFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignHdfsInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 文件服务
 * @author dbh
 */
@Component
@FeignClient(contextId = "remoteHdfsService", value = ServiceNameConstants.MODELING_SERVICE, configuration = FeignHdfsInterceptor.class, fallbackFactory = RemoteHdfsFallbackFactory.class)
public interface RemoteHdfsService {

    //初始化hdfs目录
    @GetMapping(value = "/model/file/initModelLibraryPath")
    public JSONObject initModelLibraryPath(@RequestParam("tenantId") Long tenantId);

    //删除目录
    @GetMapping(value = "/model/file/deleteModelLibraryPath")
    public JSONObject deleteModelLibraryPath(@RequestParam("tenantId") Long tenantId);

}
