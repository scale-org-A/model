package com.ikas.ai.server.module.model.controller;

import cn.hutool.core.date.DateUtil;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.model.model.ModelAppUsage;
import com.ikas.ai.server.module.model.model.dto.ModelAppLogDTO;
import com.ikas.ai.server.module.model.service.ModelAppUsageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 应用中心-应用检测-模型应用使用情况api
 *
 * @author lv.yi
 */
@RestController
@RequestMapping("/model/app/usage")
public class ModelAppUsageController {

    @Resource
    private ModelAppUsageService modelAppUsageService;

    /**
     * 获取服务调用次数
     *
     * @return 通用返回
     */
    @GetMapping("/count/{appId}")
    public JsonResult count(@PathVariable("appId") Long appId, Integer groupBy) {
        return JsonResult.ok(modelAppUsageService.countByGroup(appId, groupBy));
    }

    /**
     * 获取服务调用时长-类型分组(周、日、月)
     *
     * @return 通用返回
     */
    @GetMapping("/time/{appId}")
    public JsonResult time(@PathVariable("appId") Long appId, Integer groupBy) {
        return JsonResult.ok(modelAppUsageService.timeByGroup(appId, groupBy));
    }

    /**
     * 获取服务调用时长-时间范围查询
     *
     * @return 通用返回
     */
    @GetMapping("/{appId}")
    @Pageable(sortBy = "id",sortType = "desc")
    public JsonResult groupByUserId(@PathVariable("appId") Long appId, Long userId, Date start, Date end) {
        if (end == null) {
            end = new Date();
        }
        if (start == null) {
            start = DateUtil.beginOfDay(end);
        }
        return JsonResult.ok(modelAppUsageService.groupByUserId(appId, userId, start, end));
    }

    /**
     * 分页查询应用调用记录
     *
     * @return 通用返回
     */
    @GetMapping("/page/{appId}")
    @Pageable(sortType = "desc")
    public JsonResult page(@PathVariable("appId") Long appId, ModelAppUsage usage,
                           Date start, Date end, Long min, Long max) {
        usage.setAppId(appId);
        return JsonResult.ok(modelAppUsageService.list(usage, start, end, min, max));
    }

    /**
     * 查看流程执行日志
     *
     * @return 通用返回
     */
    @GetMapping("/log/{id}")
    @Pageable(sortType = "", sortBy = "", autoTrigger = false)
    public JsonResult logs(@PathVariable("id") Long id, ModelAppLogDTO modelAppLogDTO) {
        return JsonResult.ok(modelAppUsageService.allLogs(id, modelAppLogDTO));
    }

}
