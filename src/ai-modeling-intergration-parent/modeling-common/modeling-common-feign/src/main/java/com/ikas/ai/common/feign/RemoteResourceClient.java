package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import com.ikas.ai.common.model.dto.DbQueryDataDTO;
import com.ikas.ai.common.model.dto.TemplateProjectDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * 流程运行操作
 * @author cui.haodong
 */
@Component
@FeignClient(contextId = "RemoteResourceClient", value = ServiceNameConstants.MODELING_RESOURCE_CENTER, configuration = {FeignInterceptor.class})
public interface RemoteResourceClient {

    /**
     * 提供开放给其他平台的导入接口
     * @param templateProjectDtoDto
     * @return
     */
    @PutMapping("/template/receiveFromPlatformForTemplateProject")
    JSONObject receiveFromPlatformForTemplateProject(@RequestBody TemplateProjectDto templateProjectDtoDto);

    /**
     * 根据sql语句查询数据
     *
     * @param sourceId
     * @param dbQueryDataDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/datasource/jdbc/{sourceId}/database/data/sql/query")
    JSONObject queryData(@PathVariable("sourceId") Long sourceId, @RequestBody DbQueryDataDTO dbQueryDataDTO);

    /**
     * 按理来说本接口应该用数据集id去查询，但由于前端离线数据集组件的下拉列表中查询资源中心的数据集时，
     * 将clusterTableName绑定成了id，所以这里不得不这样去查询
     * @param clusterTableName
     * @return
     */
    @GetMapping("/dataset/getByClusterTableName/{clusterTableName}")
    JSONObject getDataSetByClusterTableName(@PathVariable("clusterTableName") String clusterTableName);
}

