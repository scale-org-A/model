package com.ikas.ai.server.module.model.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorRuleAddDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorRuleConfigDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorRuleUpdateDTO;
import com.ikas.ai.server.module.model.service.ModelAppMonitorRuleService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 应用中心-应用管理-资源规则配置
 *
 * @author lv.yi
 */
@RestController
@RequestMapping("/model/app/monitor")
@SaCheckPermission(value = "resource:rule:config")
public class ModelAppMonitorRuleController extends BaseController {

    @Resource
    private ModelAppMonitorRuleService modelAppMonitorRuleService;

    /**
     * 告警规则分页查询
     *
     * @param ruleNo
     * @param ruleName
     * @param status
     * @return
     */
    @GetMapping("/page")
    @Pageable(sortBy = "id", sortType = "desc")
    public JsonResult page(@RequestParam(value = "ruleNo", required = false) String ruleNo,
                           @RequestParam(value = "ruleName", required = false) String ruleName,
                           @RequestParam(value = "status", required = false) Integer status) {
        return JsonResult.ok(modelAppMonitorRuleService.page(ruleNo, ruleName, status, getTenantId()));
    }

    /**
     * 新增告警规则
     *
     * @param modelAppMonitorRuleAddDTO
     * @return
     */
    @PostMapping("/add")
    public JsonResult add(@RequestBody ModelAppMonitorRuleAddDTO modelAppMonitorRuleAddDTO) {
        modelAppMonitorRuleService.add(modelAppMonitorRuleAddDTO, getUser());
        return JsonResult.ok();
    }

    /**
     * 编辑告警规则
     *
     * @param modelAppMonitorRuleUpdateDTO
     * @return
     */
    @PostMapping("/update")
    public JsonResult update(@RequestBody ModelAppMonitorRuleUpdateDTO modelAppMonitorRuleUpdateDTO) {
        modelAppMonitorRuleService.update(modelAppMonitorRuleUpdateDTO, getUser());
        return JsonResult.ok();
    }


    /**
     * 配置告警规则
     *
     * @param modelAppMonitorRuleConfigDTO
     * @return
     */
    @PostMapping("/configRule")
    public JsonResult configRule(@RequestBody ModelAppMonitorRuleConfigDTO modelAppMonitorRuleConfigDTO) {
        modelAppMonitorRuleService.configRule(modelAppMonitorRuleConfigDTO);
        return JsonResult.ok();
    }

    /**
     * 获取该规则的配置
     *
     * @param id
     * @return
     */
    @GetMapping("/getConfigRule/{id}")
    public JsonResult getConfigRule(@PathVariable Long id) {
        return JsonResult.ok(modelAppMonitorRuleService.getConfigRule(id));
    }

    /**
     * 启用、禁用告警规则
     *
     * @param id id
     * @return 通用返回
     */
    @PostMapping("/status/{id}")
    public JsonResult status(@PathVariable("id") Long id,
                             @RequestParam("status") Integer status) {
        modelAppMonitorRuleService.status(id, status, getUser().getUserName(), getUser().getTenantId());
        return JsonResult.ok();
    }

    /**
     * 删除告警规则
     *
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        modelAppMonitorRuleService.delete(id, getUser().getUserName());
        return JsonResult.ok();
    }

    /**
     * 批量删除告警规则
     *
     * @param ids
     * @return
     */
    @DeleteMapping("/batch")
    public JsonResult batchDelete(@RequestParam("ids") List<Long> ids) {
        modelAppMonitorRuleService.removeByIds(ids, getUser().getUserName());
        return JsonResult.ok();
    }

}
