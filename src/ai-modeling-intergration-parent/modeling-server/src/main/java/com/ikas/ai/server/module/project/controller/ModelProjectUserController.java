package com.ikas.ai.server.module.project.controller;

import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StopWatch;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUserSaveBatchDTO;
import com.ikas.ai.server.module.project.model.dto.ModelProjectUserUpdateDTO;
import com.ikas.ai.server.module.project.model.entity.ModelProcUser;
import com.ikas.ai.server.module.project.model.entity.ModelProjectJoinModelProUser;
import com.ikas.ai.server.module.project.model.entity.ModelProjectJoinProcDef;
import com.ikas.ai.server.module.project.model.entity.ModelProjectUserJoinUser;
import com.ikas.ai.server.module.project.service.ModelProcPermissionCodeService;
import com.ikas.ai.server.module.project.service.ModelProcUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 建模中心-建模工程-用户管理、参与的工程
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-11-04 09:35:30
 */
@Slf4j
@RestController
@RequestMapping("/modelproc/user")
public class ModelProjectUserController {

    @Autowired
    private ModelProcUserService modelProcUserService;
    @Autowired
    private ModelProcPermissionCodeService modelProcPermissionCodeService;

    /**
     * 我管理的工程、我参与的工程分页列表查询接口
     *
     * @param name     工程名称(模糊搜索)
     * @param type     类型 1：我管理的工程 2:我参与的工程
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return
     */
    @GetMapping("/pageList")
    public String pageList(@RequestParam(value = "name", required = false) String name,
                           @RequestParam(value = "type", required = false) Integer type,
                           @RequestParam(value = "page", required = false) Integer pageNum,
                           @RequestParam(value = "size", required = false) Integer pageSize) {
        StopWatch s = new StopWatch();
        s.start();
        PageInfo<ModelProjectJoinProcDef> pageInfo = modelProcUserService.pageList(name, type, LoginHelper.getLoginUser(), pageNum, pageSize);
        s.stop();
        log.info("dataView elapsed time in milliseconds: " + s.getElapsedTime());
        return JsonResult.success(pageInfo);
    }
    /**
     * 有权限的工程列表(1、我管理的工程 2.我参与的工程)
     *
     * @return
     */
    @GetMapping("/modelProjectList")
    public JsonResult list() {
        List<ModelProjectJoinModelProUser> list = modelProcUserService.modelProjectList(LoginHelper.getLoginUser());
        return JsonResult.ok(list);
    }

    /**
     * 根据工程id获取工程管理者
     *
     * @return
     */
    @GetMapping("/modelProject/adminList")
    public JsonResult adminList(@RequestParam Long modelProjectId) {
        return JsonResult.ok(modelProcUserService.adminList(modelProjectId));
    }

    /**
     * 工程成员管理分页列表
     *
     * @param modelProjectId 工程ID
     * @param pageNum        页码
     * @param pageSize       每页数量
     * @return
     */
    @GetMapping("/userPageList")
    public String userPageList(@RequestParam(value = "modelProjectId", required = true) Long modelProjectId,
                               @RequestParam(value = "page", required = false) Integer pageNum,
                               @RequestParam(value = "size", required = false) Integer pageSize) {
        StopWatch s = new StopWatch();
        s.start();
        PageInfo<ModelProjectUserJoinUser> result = modelProcUserService.userPageList(modelProjectId, pageNum, pageSize);
        s.stop();
        log.info("dataView elapsed time in milliseconds: " + s.getElapsedTime());
        return JsonResult.success(result);
    }



    /**
     * 工程批量更新成员
     *
     * @param dto
     * @return
     */
    @PostMapping("/saveBatch")
    public JsonResult saveBatch(@RequestBody ModelProjectUserSaveBatchDTO dto) {
        modelProcUserService.saveBatch(dto, LoginHelper.getLoginUser());
        return JsonResult.ok();
    }

    /**
     * 修改工程成员
     *
     * @param modelProjectUserUpdateDTO
     * @return
     */
    @PostMapping("/update")
    @Deprecated
    public JsonResult update(@RequestBody ModelProjectUserUpdateDTO modelProjectUserUpdateDTO) {
        ModelProcUser model = modelProcUserService.update(modelProjectUserUpdateDTO);
        return JsonResult.ok(model);
    }

    /**
     * 删除工程成员
     *
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    public JsonResult delete(@PathVariable("id") Long id) {
        modelProcUserService.delete(id);
        return JsonResult.ok();
    }


    /**
     * 获取使用工程只读权限code列表
     *
     * @return
     */
    @GetMapping("/permissionCode")
    public String getPermissionCode() {
        return JsonResult.success(modelProcPermissionCodeService.list()
                .stream().map(p -> p.getCode()).collect(Collectors.toList()));
    }
}