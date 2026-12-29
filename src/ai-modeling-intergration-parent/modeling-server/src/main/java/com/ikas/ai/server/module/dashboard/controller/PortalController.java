package com.ikas.ai.server.module.dashboard.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.dashboard.model.*;
import com.ikas.ai.server.module.dashboard.service.PortalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 首页管理控制类
 * @author dbh
 */
@RestController
@RequestMapping("/portal")
public class PortalController extends BaseController {

    @Resource
    private PortalService portalService;

    /**
     * 按租户统计资源信息
     * @param queryType 查询类型： cpu/memory/disk
     * @return
     */
    @GetMapping("/resourceStatisticByTenant/{queryType}")
    public JsonResult resourceStatisticByTenant(@PathVariable("queryType") String queryType){
        TenantResourceVO tenantResourceVO = portalService.statisticByTenant(queryType);
        return JsonResult.ok(tenantResourceVO);
    }

    /**
     * 汇总统计
     * @return
     */
    @GetMapping("/statisticCount")
    public JsonResult statisticCount(){
        DataCountVO dataCountVO = portalService.statisticCount(getTenantId());
        return JsonResult.ok(dataCountVO);
    }
    /**
     * 模型总数统计
     * @return
     */
    @GetMapping("/modelTotal")
    public JsonResult modelTotal(){
        Long total = portalService.modelTotal(getTenantId());
        return JsonResult.ok(total);
    }

    /**
     * 应用模板统计
     * @return
     */
    @GetMapping("/modelTemplate")
    public JsonResult modelTelplate(){
        ModelTelplateVO modelTelplateVO = portalService.modelTelplate(getTenantId());
        return JsonResult.ok(modelTelplateVO);
    }

    /**
     * 模型算法统计
     * @return
     */
    @GetMapping("/modelAlgorithm")
    public JsonResult modelAlgorithm(){
        AlgorithmModelVO modelTypeVO = portalService.modelAlgorithm(getTenantId());
        return JsonResult.ok(modelTypeVO);
    }

    /**
     * 成果来源
     * @return
     */
    @GetMapping("/resultSource")
    public JsonResult resultSource(){
        List<ResultSourceVO> result = portalService.resultSource(getTenantId());
        return JsonResult.ok(result);
    }

    /**
     * 模型调用热度TOP10
     * @param queryTag one_day: 近1天， three_day : 近三天  week: 近一周
     * @return
     */
    @GetMapping("/invocationTop/{queryTag}")
    public JsonResult invocationTop(@PathVariable("queryTag") String queryTag){
        List<InvocationTopVO> result = portalService.invocationTop(queryTag, getTenantId());
        return JsonResult.ok(result);
    }

    /**
     * 模型调用变化趋势 统计
     * @param queryTag week: 近一周，month: 近一月， half: 近半年, year, 近一年
     * @return
     */
    @GetMapping("/invocationTrend/{queryTag}")
    public JsonResult invocationTrend(@PathVariable("queryTag") String queryTag){
        List<InvocationTrendVO> result = portalService.invocationTrend(queryTag, getTenantId());
        return JsonResult.ok(result);
    }


    /**
     * 资源使用情况TOP5
     * @param queryTag cpu/memory/disk
     * @return
     */
    @GetMapping("/resourceUseTop5/{queryTag}")
    public JsonResult resourceUseTop5(@PathVariable("queryTag") String queryTag){
        ResourceUseTopVO result = portalService.resourceUseTop5(queryTag, getTenantId());
        return JsonResult.ok(result);
    }

    /**
     * 数据接入统计
     * @return
     */
    @GetMapping("/dataAccess")
    public JsonResult dataAccess(){
        List<DataAccessVO> result = portalService.dataAccess(getTenantId());
        return JsonResult.ok(result);
    }

    /**
     * 数据存储统计
     * @return
     */
    @GetMapping("/dataStore")
    public JsonResult dataStore(){
        DataStoreVO dataStoreVO = portalService.dataStore(getTenantId());
        return JsonResult.ok(dataStoreVO);
    }

    /**
     * 建模组件统计
     * @return
     */
    @GetMapping("/modelingComponent")
    public JsonResult modelingComponent(){
        ModelComponentVO modelComponentVO = portalService.modelingComponent(getTenantId());
        return JsonResult.ok(modelComponentVO);
    }
}
