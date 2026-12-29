package com.ikas.ai.server.module.model.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.google.common.collect.Lists;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorAlarmAddDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorAlarmResourceDTO;
import com.ikas.ai.server.module.model.service.ModelAppMonitorAlarmService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 应用中心-应用管理-告警列表
 *
 * @author lv.yi
 */
@RestController
@RequestMapping("/model/app/monitor/alarm")
@SaCheckPermission(value = "resource:alarm:list")
public class ModelAppMonitorAlarmController extends BaseController {

    @Resource
    private ModelAppMonitorAlarmService modelAppMonitorAlarmService;


    /**
     * 告警列表分页查询
     *
     * @param alarmName
     * @param publishStatus
     * @param startTime
     * @param endTime
     * @param appType
     * @param projectName
     * @return
     */
    @GetMapping("/page")
    @Pageable(sortBy = "id", sortType = "desc")
    public JsonResult page(@RequestParam(value = "alarmName", required = false) String alarmName,
                           @RequestParam(value = "publishStatus", required = false) Integer publishStatus,
                           @RequestParam(value = "startTime") Date startTime,
                           @RequestParam(value = "endTime") Date endTime,
                           @RequestParam(value = "appType", required = false) Integer appType,
                           @RequestParam(value = "projectName", required = false) String projectName) {
        return JsonResult.ok(modelAppMonitorAlarmService.page(alarmName, publishStatus, startTime, endTime, appType, projectName, getTenantId()));
    }

    /**
     * 新增告警
     *
     * @param modelAppMonitorAlarmAddDTO
     * @return
     */
    @PostMapping("/add")
    public JsonResult add(@RequestBody ModelAppMonitorAlarmAddDTO modelAppMonitorAlarmAddDTO) {
        modelAppMonitorAlarmService.add(modelAppMonitorAlarmAddDTO, getUser());
        return JsonResult.ok();
    }

    @PostMapping("/addAlarm")
    public JsonResult addAlarm(@RequestBody ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO) {
        modelAppMonitorAlarmService.judge(Lists.newArrayList(modelAppMonitorAlarmResourceDTO));
        return JsonResult.ok();
    }

    /**
     * 删除告警
     *
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        modelAppMonitorAlarmService.delete(id, getUser().getUserName());
        return JsonResult.ok();
    }
}
