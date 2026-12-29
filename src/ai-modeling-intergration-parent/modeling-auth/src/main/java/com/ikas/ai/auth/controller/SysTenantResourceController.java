package com.ikas.ai.auth.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.auth.service.SysTenantResourceService;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.handle.JsonResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 租户资源控制类
 * @author dbh
 */
@RestController
@RequestMapping("/sys/tenant/resource")
public class SysTenantResourceController extends BaseController {

    @Resource
    private SysTenantResourceService sysTenantResourceService;

    /**
     * 通过租户id获取资源列表
     * @param configType 配置类型， self：租户本身配置，app应用配置
     * @return
     */
    @GetMapping("/list/{tenantId}")
    public JsonResult list(@PathVariable("tenantId") Long tenantId, String configType){
        List<SysTenantResourceConfigVO> list = sysTenantResourceService.listConfig(tenantId, configType);
        return JsonResult.ok(list);
    }

    /**
     * 获取所有租户资源汇总
     * @param configType
     * @return
     */
    @GetMapping("/listAll")
    public JsonResult listAll(String configType){
        List<SysTenantResourceConfigVO> list = sysTenantResourceService.listConfig(null , configType);
        return JsonResult.ok(list);
    }
}
