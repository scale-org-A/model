package com.ikas.ai.auth.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.BaseController;
import com.ikas.ai.auth.model.dto.SysPermissionAddDTO;
import com.ikas.ai.auth.model.dto.SysPermissionUpdateDTO;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.auth.model.vo.PermissionVO;
import com.ikas.ai.auth.service.SysPermissionService;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.handle.JsonResult;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 权限管理
 *
 * @author deng.baohui
 * @description 权限模板管理接口
 * @date 2021/12/1
 */
@RestController
@RequestMapping("/sys/permission")
public class SysPermissionController extends BaseController {


    @Resource
    private SysPermissionService sysPermissionService;

    /**
     * 权限管理分页查询
     * @return
     * @ColumnCheck(value = COLUMN_NAMES) String sortColumnName
     */
    @GetMapping("/page")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:permission:list")
    public String pageQuery(@RequestParam(value = "name", required = false) String name,
                                          @RequestParam(value = "type", required = false) Integer type,
                                          @RequestParam(value = "menuLevel", required = false) Integer level,
                                          @RequestParam(value = "page", required = false) Integer page,
                                          @RequestParam(value = "size", required = false) Integer size,
                                          @RequestParam(value = "sc", required = false) String sortColumnName,
                                          @RequestParam(value = "so", required = false) String sortOrder) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        PageUtil.configPageHelper(page, size, sortColumnName, sortOrder, "orderby", "asc");
        List<SysPermission> list = sysPermissionService.pageQuery(getTenantId(), name, type, level);
        PageInfo<SysPermission> pageInfo = new PageInfo<>(list);
        jsonResult.add(pageInfo);
        return jsonResult.toJSON();
    }

    /**
     * 选择菜单(添加、修改菜单)
     */
    @GetMapping("/getMenuList")
    public String getMenuList() {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        //查询列表数据
        List<SysPermission> menuList = sysPermissionService.queryNotButtonList(getTenantId());
        //添加顶级菜单
        SysPermission root = SysPermission.builder().build();
        root.setId(0L);
        root.setCode("0");
        root.setName("顶级菜单");
        root.setPid(-1L);
        root.setOpen(true);
        menuList.add(0, root);
        jsonResult.add("menuList", menuList);
        return jsonResult.toJSON();
    }

    /**
     * 通过id查询菜单信息
     * @return
     */
    @GetMapping("/info/{id}")
    @SaCheckPermission(value = "system:permission:update")
    public String info(@PathVariable("id") String id) {
        JsonResult jsonResult = JsonResult.ok();
        SysPermission sysPermission = sysPermissionService.getById(id);
        jsonResult.add(sysPermission);
        return jsonResult.toJSON();
    }

    /**
     * 保存信息
     * @return
     */
    @PostMapping("/save")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:permission:add")
    public String save(@RequestBody SysPermissionAddDTO sysPermissionAddDTO) {
        SysPermission permission = SysPermission.builder().build();
        BeanUtil.copyProperties(sysPermissionAddDTO,permission);
        sysPermissionService.saveOrUpdatePermission(permission);
        return JsonResult.success();
    }

    /**
     * 修改信息
     * @return
     */
    @PostMapping("/update")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:permission:update")
    public String update(@RequestBody SysPermissionUpdateDTO sysPermissionUpdateDTO) {
        SysPermission permission = sysPermissionService.getById(sysPermissionUpdateDTO.getId());
        Assert.notNull(permission, "数据不存在");
        BeanUtil.copyProperties(sysPermissionUpdateDTO, permission, "code");
        sysPermissionService.saveOrUpdatePermission(permission);
        return JsonResult.success();
    }

    /**
     * 删除权限菜单
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = "system:permission:delete")
    public String delete(@PathVariable("id") Long id) {
        sysPermissionService.deleteById(getTenantId(), id);
        return JsonResult.success();
    }

    /**
     * 生成按钮权限
     * @param permissionVo 权限信息
     * @return String
     */
    @PostMapping("/generateButton")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    public String generateButton(@RequestBody @Valid PermissionVO permissionVo) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        SysPermission sysPermission = sysPermissionService.getById(permissionVo.getMenuId());
        Assert.notNull(sysPermission, "当前菜单不存在");
        sysPermissionService.generateButton(permissionVo);
        jsonResult.setMessage("生成按钮权限成功");
        return jsonResult.toJSON();
    }

}
