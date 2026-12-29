package com.ikas.ai.server.module.project.controller;


import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StopWatch;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.project.enums.ProcUserTypeEnum;
import com.ikas.ai.server.module.project.model.dto.ModelProjectAddDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectDetailDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUpdateDTO;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import com.ikas.ai.server.module.project.model.entity.ModelProjectJoinProcDef;
import com.ikas.ai.server.module.project.service.ModelProcUserService;
import com.ikas.ai.server.module.project.service.ModelProjectService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 建模中心-建模工程
 */
@Slf4j
@RestController
@RequestMapping("/mproj")
public class ModelProjectController {

    @Autowired
    private ModelProjectService modelprojectService;

    @Resource
    private ModelProcUserService modelProcUserService;

    /**
     * 创建工程
     *
     * @param modelProjectAddDTO
     * @return
     */
    @PostMapping("/new")
    public JsonResult addModelProject(@RequestBody ModelProjectAddDTO modelProjectAddDTO) {
        ModelProject model = modelprojectService.save(modelProjectAddDTO, LoginHelper.getLoginUser());
        return JsonResult.ok(model);
    }

    /**
     * 修改工程
     *
     * @param modelProjectUpdateDTO
     * @return
     */
    @PostMapping("/update")
    public JsonResult update(@RequestBody ModelProjectUpdateDTO modelProjectUpdateDTO) {
        modelProcUserService.checkProjectUser(LoginHelper.getLoginUser(), ProcUserTypeEnum.MANAGE, modelProjectUpdateDTO.getId());
        ModelProject model = modelprojectService.update(modelProjectUpdateDTO);
        return JsonResult.ok(model);
    }

    /**
     * 打开工程
     *
     * @param id
     * @return
     */
    @GetMapping("/open/{id}")
    public JsonResult openModelProject(@PathVariable("id") Long id) {
        ModelProjectDetailDTO detail = modelprojectService.detail(id);
        return JsonResult.ok(detail);
    }

    /**
     * 判断该工程是否为空
     *
     * @param id
     * @return
     */
    @GetMapping("/isEmpty/{id}")
    public JsonResult isEmpty(@PathVariable("id") Long id) {
        boolean b = modelprojectService.isEmpty(id);
        return JsonResult.ok(b);
    }

    /**
     * 查询工程列表
     *
     * @return
     */
    @GetMapping("/list")
    public JsonResult list() {
        List<ModelProject> list = modelprojectService.list();
        return JsonResult.ok(list);
    }

    /**
     * 根据租户查询工程列表
     *
     * @return
     */
    @GetMapping("/listByTenant")
    public JsonResult listByTenant() {
        long tenantId = LoginHelper.getTenantId();
        List<ModelProject> list = modelprojectService.listByTenantId(tenantId);
        return JsonResult.ok(list);
    }

    /**
     * 全部工程-分页查询
     *
     * @param name     工程名称(模糊搜索)
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return
     */
    @GetMapping("/pageList")
    public String pageList(@RequestParam(value = "name", required = false) String name,
                           @RequestParam(value = "page", required = false) Integer pageNum,
                           @RequestParam(value = "size", required = false) Integer pageSize) {
        StopWatch s = new StopWatch();
        s.start();
        PageInfo<ModelProjectJoinProcDef> pageInfo = modelprojectService.pageList(name, pageNum, pageSize);
        s.stop();
        log.info("dataView elapsed time in milliseconds: " + s.getElapsedTime());
        return JsonResult.success(pageInfo);
    }


    /**
     * 删除工程
     *
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        modelProcUserService.checkProjectUser(LoginHelper.getLoginUser(), ProcUserTypeEnum.MANAGE, id);
        modelprojectService.delete(id);
        return JsonResult.ok();
    }
}
