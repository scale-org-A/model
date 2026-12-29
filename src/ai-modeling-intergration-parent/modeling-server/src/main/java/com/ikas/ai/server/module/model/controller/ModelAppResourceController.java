package com.ikas.ai.server.module.model.controller;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.BaseController;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.filesystem.service.HdfsService;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.service.ModelAppResourceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 应用中心-应用管理-应用资源api
 */
@RestController
@RequestMapping("/model/app/resource")
public class ModelAppResourceController extends BaseController {

    @Resource
    private ModelAppResourceService appResourceService;
    @Resource
    private HdfsService hdfsService;

    /**
     * 获取汇总资源信息
     * @param tenantId
     * @return
     */
    @GetMapping("/totalResource")
    public JsonResult totalResource(Long tenantId){
        if (tenantId == null) {
            JSONObject jsonObject = appResourceService.totalResource();
            return JsonResult.ok(jsonObject);
        } else {
            JSONObject jsonObject = appResourceService.totalResourceByTenant(tenantId);
            return JsonResult.ok(jsonObject);
        }
    }

    /**
     * 获取磁盘总资源
     * @return
     */
    @GetMapping("/totalDiskCapacity")
    public JsonResult totalDiskCapacity(){
        Long fsCapacity = hdfsService.getFsCapacity();
        if(fsCapacity == null){
            throw new BusinessException("获取HDFS容量出错, 值：" + fsCapacity);
        }
        BigDecimal disk_num = new BigDecimal(fsCapacity.doubleValue()/1024/1024/1024);
        double maxDisk = disk_num.setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
        return JsonResult.ok(maxDisk);
    }

    /**
     * 获取租户使用的磁盘大小
     *
     * @return byte
     */
    @GetMapping("/getTenantDiskConsumed")
    public JsonResult getTenantDiskConsumed() {
        return JsonResult.ok(appResourceService.getTenantDiskConsumed(getTenantId()));
    }

    /**
     * 获取应用使用的磁盘大小
     *
     * @param appId 发布之后用应用的id， 没发布用流程id
     * @return byte
     */
    @GetMapping("/getaAppDiskConsumed")
    public JsonResult getaAppDiskConsumed(@RequestParam(value = "appId", required = true)Long appId) {
        return JsonResult.ok(appResourceService.getaAppDiskConsumed(appId));
    }

    /**
     * 获取单个应用的QPS
     *
     * @param appId  appId
     * @return Double
     */
    @GetMapping("/getQpsByAppId")
    public JsonResult getQpsByAppId(@RequestParam(value = "appId", required = true)Long appId){
        return JsonResult.ok(appResourceService.getQpsByAppId(appId));
    }

    /**
     * 获取多个应用的QPS
     *
     * @param appIds appIds
     * @return Map<Long, Double>
     */
    @GetMapping("/getQpsByAppIds")
    public JsonResult getQpsByAppIds(@RequestBody List<Long> appIds){
        return JsonResult.ok(appResourceService.getQpsByAppIds(appIds));
    }

    /**
     * 获取单个租户的QPS
     *
     * @return Double
     */
    @GetMapping("/getQpsTenantId")
    public JsonResult getQpsTenantId(){
        return JsonResult.ok(appResourceService.getQpsTenantId(getTenantId()));
    }

    /**
     * 获取多租户的QPS
     *
     * @param tenantIds tenantIds
     * @return Map<Long, Double>
     */
    @GetMapping("/getQpsByTenantIds")
    public JsonResult getQpsByTenantIds(@RequestBody List<Long> tenantIds){
        return JsonResult.ok(appResourceService.getQpsByTenantIds(tenantIds));
    }


}
