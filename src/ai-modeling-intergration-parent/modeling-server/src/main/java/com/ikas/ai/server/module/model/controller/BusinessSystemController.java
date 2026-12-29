package com.ikas.ai.server.module.model.controller;

import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.model.model.BusinessSystem;
import com.ikas.ai.server.module.model.model.dto.BusinessSystemPageDto;
import com.ikas.ai.server.module.model.model.dto.ModelAppPageDto;
import com.ikas.ai.server.module.model.service.BusinessSystemService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author: wang.qining
 * @date: 2023/10/23 16:04
 */
@RestController
@RequestMapping("/businessSystem")
public class BusinessSystemController {

    @Resource
    private BusinessSystemService service;

    @PostMapping("/add")
    public JsonResult add(@RequestBody BusinessSystem businessSystem) {
        service.add(businessSystem);
        return JsonResult.ok();
    }

    @PostMapping("/update")
    public JsonResult update(@RequestBody BusinessSystem businessSystem) {
        service.modify(businessSystem);
        return JsonResult.ok();
    }

    @GetMapping("/page")
    public JsonResult page(BusinessSystemPageDto dto) {
        return JsonResult.ok(service.pageList(dto));
    }

    /**
     * 获取当前租户下所有的应用
     * @return
     */
    @GetMapping("/appList")
    public JsonResult appList() {
        return JsonResult.ok(service.appList());
    }

    @GetMapping("/getAppIds/{id}")
    public JsonResult getAppIds(@PathVariable("id") Long id) {
        return JsonResult.ok(service.getAppIds(id));
    }

    @PostMapping("/delete/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        service.removeById(id);
        return JsonResult.ok();
    }

    @PostMapping("/addApps/{type}/{id}")
    public JsonResult addApps(@PathVariable("id") Long id, @PathVariable("type") Integer type, @RequestBody List<Long> appIds) {
        service.addApps(id, type, appIds);
        return JsonResult.ok();
    }

    @PostMapping("/deleteApps/{id}")
    public JsonResult deleteApps(@PathVariable("id") Long id, @RequestBody List<Long> appIds) {
        service.deleteApps(id, appIds);
        return JsonResult.ok();
    }

    /**
     * 获取当前业务系统关联的所有应用。分页
     * @param id
     * @param dto
     * @return
     */
    @GetMapping("/getAppPage/{id}")
    public JsonResult getApps(@PathVariable("id") Long id, ModelAppPageDto dto) {
        return JsonResult.ok(service.getAppPage(id, dto));
    }

    /**
     * 获取当前业务系统关联的所有应用。不分页
     * @param id
     * @param dto
     * @return
     */
    @GetMapping("/getAppList/{id}")
    public JsonResult getAppList(@PathVariable("id") Long id, ModelAppPageDto dto) {
        return JsonResult.ok(service.getAppList(id, dto));
    }

    @GetMapping("/operationStatistics/{id}")
    public JsonResult operationStatistics(@PathVariable("id") Long id) {
        return JsonResult.ok(service.operationStatistics(id));
    }

    @GetMapping("/isAdmin")
    public JsonResult isAdmin() {
        return JsonResult.ok(service.isAdmin());
    }
}
