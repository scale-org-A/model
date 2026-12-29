package com.ikas.ai.auth.controller;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.dto.DataRuleQueryDTO;
import com.ikas.ai.auth.service.DataRuleService;
import com.ikas.ai.common.model.base.DataRule;
import com.ikas.ai.handle.JsonResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 数据规则管理类
 * @author dbh
 */
@Validated
@RestController
@RequestMapping("/data/rule")
public class DataRuleController extends BaseController {

    @Resource
    private DataRuleService dataRuleService;

    /**
     * 分页查询
     * @param dataRule
     * @return
     */
    @GetMapping("/pageQuery")
    @Pageable
    public JsonResult pageQuery(@Valid DataRuleQueryDTO dataRule){
        checkBlank(dataRule.getMenuId(),"菜单ID不能为空");
        List<DataRule> list = dataRuleService.pageQuery(dataRule);
        return JsonResult.ok(list);
    }

    /**
     * 保存或修改数据
     * @param dataRule
     * @return
     */
    @RequestMapping(value = "/saveOrUpdate",method = {RequestMethod.POST, RequestMethod.PUT})
    public String saveOrUpdate(@RequestBody @Valid DataRule dataRule){
        dataRuleService.saveOrUpdate(dataRule);
        return JsonResult.success();
    }

    /**
     * 删除数据
     * @param id
     * @return
     */
    @DeleteMapping("/delete")
    public String delete(String id){
        DataRule dataRule = dataRuleService.getById(id);
        Assert.notNull(dataRule,"数据不存在");
        dataRuleService.removeById(id);
        return JsonResult.success();
    }

    /**
     * 查询详情
     * @param id
     * @return
     */
    @GetMapping("/queryById")
    public String queryById(String id){
        DataRule dataRule = dataRuleService.getById(id);
        return JsonResult.success(dataRule);
    }

}
