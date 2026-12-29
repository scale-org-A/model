package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.interceptor.FeignInterceptorSpecial;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * 流程运行操作
 * @author cui.haodong
 */
@Component
@FeignClient(contextId = "RemoteResourceReferenceClient", value = ServiceNameConstants.MODELING_SERVICE, configuration = {FeignInterceptorSpecial.class})
public interface RemoteResourceReferenceClient {

    /**
     * 删除数据集引用
     * @param tableName
     * @return
     */
    @PostMapping("/mode/dataset/removeReference/{tableName}")
    JSONObject removeReference(@PathVariable("tableName") String tableName);

    /**
     * 增加数据集引用
     * @param tableName
     * @return
     */
    @PostMapping("/mode/dataset/addReference/{tableName}")
    JSONObject addReference(@PathVariable("tableName") String tableName);

    /**
     * 尝试删除表
     * @param tableName
     * @return
     */
    @DeleteMapping("/mode/dataset/tryDelete/{tableName}")
    JSONObject tryDeleteTableName(@PathVariable("tableName") String tableName);

    /**
     * 尝试删除数据源
     * @param dataSourceId 数据源id
     * @return
     */
    @DeleteMapping("/mode/dataset/tryDeleteDataSource/{dataSourceId}")
    JSONObject tryDeleteDataSource(@PathVariable("dataSourceId") Long dataSourceId);

    /**
     * 尝试删除数据视图
     * @param dataViewId 数据视图id
     * @return
     */
    @DeleteMapping("/mode/dataset/tryDeleteDataView/{dataViewId}")
    JSONObject tryDeleteDataView(@PathVariable("dataViewId") Long dataViewId);
}

