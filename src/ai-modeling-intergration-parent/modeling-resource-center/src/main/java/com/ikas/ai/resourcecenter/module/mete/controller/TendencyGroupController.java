package com.ikas.ai.resourcecenter.module.mete.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.mete.model.TendencyGroup;
import com.ikas.ai.resourcecenter.module.mete.service.TendencyGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @author: wang.qining
 * @date: 2023/6/28 14:03
 */
@RestController
@RequestMapping("/tendencyGroup")
public class TendencyGroupController extends BaseController {

    @Autowired
    private TendencyGroupService tendencyGroupService;

    /**
     * 保存趋势组
     */
    @PutMapping
    public JsonResult add(@RequestBody TendencyGroup tendencyGroup) {
        tendencyGroupService.add(tendencyGroup);
        return JsonResult.ok();
    }

    /**
     * 查询
     */
    @GetMapping("/list")
    public JsonResult list(@RequestParam(value = "groupName", required = false) String groupName,
                           @RequestParam(value = "plantStationId", required = false)Long plantStationId) {
        return JsonResult.ok(tendencyGroupService.list(groupName, plantStationId));
    }

    /**
     * 删除组
     */
    @DeleteMapping("/{id}")
    public JsonResult remove(@PathVariable Long id) {
        tendencyGroupService.remove(id);
        return JsonResult.ok();
    }
}
