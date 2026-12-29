package com.ikas.ai.auth.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.lang.Assert;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.BaseController;
import com.ikas.ai.auth.service.SysTenantComponentService;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.auth.model.vo.RoleAuthVO;
import com.ikas.ai.auth.service.SysPermissionService;
import com.ikas.ai.auth.service.SysRoleService;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色管理
 *
 * @author hxh
 * @description 角色管理操作管理类
 */
@Validated
@RestController
@RequestMapping("/sys/role")
public class SysRoleController extends BaseController {

    @Resource
    private SysPermissionService sysPermissionService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SysTenantComponentService sysTenantComponentService;


    /**
     * 角色分页列表
     * @param name
     * @param page
     * @param size
     * @param sortColumnName
     * @param sortOrder
     * @return
     */
    @GetMapping("/list")
    @SaCheckPermission(value = {"system:role:list"}, mode = SaMode.OR)
    public String pageQuery(@RequestParam(value = "name", required = false) String name,
                                    @RequestParam(value = "page", required = false) Integer page,
                                    @RequestParam(value = "size", required = false) Integer size,
                                    @RequestParam(value = "sc", required = false) String sortColumnName,
                                    @RequestParam(value = "so", required = false) String sortOrder) {
        PageUtil.configPageHelper(page, size, sortColumnName, sortOrder, "id", "asc");
        List<SysRole> roles = sysRoleService.pageQuery(name);
        PageInfo<SysRole> pageInfo = new PageInfo<>(roles);
        return JsonResult.success(pageInfo);
    }

    /**
     * 查询所有角色列表 - 普通用户过滤管理员角色
     * @return
     */
    @GetMapping("/selectAll")
    public String selectAll(){
        List<SysRole> roles = sysRoleService.getRoles(getTenantId(), null, null);
        return JsonResult.success(roles);
    }

    /**
     * 查询所有角色列表
     * @return
     */
    @GetMapping("/selectRoleList")
    public String selectRoleList(){
        List<SysRole> roles = sysRoleService.selectRoleList(getTenantId());
        return JsonResult.success(roles);
    }

    /**
     * 获取角色详情
     * @param id
     * @return
     */
    @GetMapping("/get/{id}")
    @SaCheckPermission("system:role:update")
    public String get(@PathVariable("id") String id){
        SysRole sysRole = sysRoleService.getById(Long.valueOf(id));
        return JsonResult.success(sysRole);
    }

    /**
     * 角色更新
     * @param role
     * @return
     */
    @PostMapping("/update")
    @SaCheckPermission(value = {"system:role:add", "system:role:update"})
    public String updateRole(@RequestBody @Valid SysRole role) {
        role.setTenantId(getTenantId());
        if (role.getId() != null) {
            sysRoleService.updateRole(role);
        } else {
            sysRoleService.addRole(role);
        }
        return JsonResult.success();
    }


    /**
     * 删除角色
     * @param ids
     * @return
     */
    @DeleteMapping("/delete")
    @SaCheckPermission("system:role:delete")
    public String deleteRole(@RequestParam("ids") List<Long> ids) {
        if(CollectionUtils.isEmpty(ids)){
            throw new BusinessException("请选择要删除的角色");
        }
        sysRoleService.deleteRoles(ids, getTenantId());
        return JsonResult.success();
    }

    /**
     * 获取租户已授权菜单列表
     * @return
     */
    @GetMapping("/getTenantMenuList/{roleId}")
    @SaCheckPermission(value = "system:role:menu-auth")
    public String getTenantMenuList(@PathVariable("roleId") Long roleId) {
        List<SysPermission> list = sysPermissionService.selectMenuListByTenant(roleId,getTenantId());
        return JsonResult.success(list);
    }


    /**
     * 根据角色id获取对应的菜单列表
     * @param roleId
     * @return
     */
    @GetMapping("/roleAuthList/{roleId}")
    public String roleAuthList(@PathVariable("roleId") Long roleId) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        List<SysPermission> list = sysPermissionService.getPermissionListByRoleId(roleId, getTenantId());
        jsonResult.add("menuIdList", list);
        return jsonResult.toJSON();
    }


    /**
     * 给角色授权操作
     * @param roleAuthVo
     * @return
     */
    @PostMapping("/setAuth")
    @SaCheckPermission("system:role:menu-auth")
    public String setAuth(@RequestBody RoleAuthVO roleAuthVo) {
        Assert.notEmpty(roleAuthVo.getMenuIdList(), "请选择菜单权限");
        roleAuthVo.setTenantId(getTenantId());
        SysRole sysRole = sysRoleService.getById(roleAuthVo.getRoleId());
        Assert.isFalse(UserConstants.SYS_SUPER_ROLE_KEY.equals(sysRole.getPermission()), "禁止操作超级管理员角色");
        sysPermissionService.setAuth(roleAuthVo);
        return JsonResult.success();
    }

    /**
     * 给角色批量关联用户
     * @param roleId
     * @param userIds
     * @return
     */
    @GetMapping("/setUserRole/{roleId}")
    public String setUserRole(@PathVariable("roleId") Long roleId,
                              @RequestParam("userIds") List<Long> userIds){
        Assert.notEmpty(userIds,"请选择需要授权用户");
        SysRole sysRole = sysRoleService.getRoleById(getTenantId(), roleId);
        Assert.notNull(sysRole,"角色数据不存在");
        sysRoleService.setUserRole(roleId,userIds, getTenantId());
        return JsonResult.success();
    }

    /**
     * 取消用户角色授权,支持单个或批量用户
     * @param userIds
     * @param roleId
     * @return
     */
    @GetMapping("/unAuth")
    public String unAuth(@RequestParam("userIds") List<Long> userIds,
                         @RequestParam("roleId") Long roleId){
        SysRole sysRole = sysRoleService.getRoleById(getTenantId(), roleId);
        Assert.notNull(sysRole,"角色数据不存在");
        sysRoleService.unAuth(roleId,userIds, getTenantId());
        return JsonResult.success();
    }

    /**
     * 根据用户id查询角色信息
     * @param userId
     * @return
     */
    @GetMapping("/getRoleListByUserId/{userId}")
    public String getRoleListByUserId(@PathVariable("userId") Long userId){
        List<SysRole> list = sysRoleService.getRoleListByUserId(getTenantId(), userId);
        return JsonResult.success(list);
    }

    /**
     * 根据用户id，获取角色名称，多个角色id用逗号拼接
     * @param id
     * @return
     */
    @GetMapping("/getRoleNameById/{id}")
    public JsonResult getRoleNameById(@PathVariable("id") String id){
        Set<String> realName = new HashSet<>();
        if(id.indexOf(",") == -1){
            SysRole sysRole = sysRoleService.getById(id);
            realName.add(sysRole != null? sysRole.getName():"");
        } else {
            String[] split = id.split(",");
            List<String> asList = Arrays.asList(split);
            List<SysRole> userList = sysRoleService.getBaseMapper().selectBatchIds(asList);
            if(!CollectionUtil.isEmpty(userList)) {
                realName.addAll(userList.stream().map(sysRole -> sysRole.getName()).collect(Collectors.toList()));
            }
        }
        return JsonResult.ok(realName.stream().collect(Collectors.joining(",")));
    }

    /**
     * 获取租户已授权内置组件列表
     * @return
     */
    @GetMapping("/getTenantComponentList/{roleId}")
    @SaCheckPermission(value = "system:role:component-auth")
    public JsonResult getTenantComponentList(@PathVariable("roleId") Long roleId) {
        return JsonResult.ok(sysTenantComponentService.selectComponentByTenant(roleId, getTenantId()));
    }

    /**
     * 对角色设置组件授权
     * @param roleId
     * @param componentList
     * @return
     */
    @PostMapping("/setComponent/{roleId}")
    @SaCheckPermission(value = "system:role:component-auth")
    public JsonResult setComponent(@PathVariable("roleId") Long roleId, @RequestBody List<String> componentList) {
        sysTenantComponentService.setComponent(getTenantId(), roleId, componentList);
        return JsonResult.ok();
    }

}
