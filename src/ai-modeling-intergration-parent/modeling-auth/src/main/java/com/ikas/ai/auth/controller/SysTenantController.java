package com.ikas.ai.auth.controller;


import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.SourceComponent;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.dto.SysTenantMenuAuthDTO;
import com.ikas.ai.auth.model.dto.SysTenantResourceDTO;
import com.ikas.ai.auth.model.dto.SysTenantSubmitAllReqDTO;
import com.ikas.ai.auth.model.vo.ResidualResourcesVO;
import com.ikas.ai.auth.model.vo.SysTenantVO;
import com.ikas.ai.auth.service.*;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.*;

/**
 * 租户配置信息
 * @author: dbh
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/sys/tenant")
@SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
public class SysTenantController extends BaseController {

    @Resource
    private SysTenantService sysTenantService;
    @Resource
    private SysTenantMenuService sysTenantMenuService;
    @Resource
    private SysTenantResourceService sysTenantResourceService;
    @Resource
    private SysPermissionService sysPermissionService;
    @Resource
    private SysTenantComponentService sysTenantComponentService;

    /**
     * 获取列表数据
     * @param sysTenant
     * @return
     */
	@GetMapping(value = "/pageQuery")
    @Pageable(sortBy = "create_time", sortType = "desc")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:list"})
    public JsonResult pageQuery(SysTenant sysTenant) {
        JsonResult result = new JsonResult();
		List<SysTenant> pageList = sysTenantService.pageQuery(sysTenant);
		result.setType(JsonResultType.OK);
		result.add(pageList);
		return result;
	}

    /**
     * 汇总一次性提交接口
     * @param sysTenantSubmitAllReqDTO
     * @return
     */
	@PostMapping("/submit")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:add", "system:tenant:update"}, mode = SaMode.OR)
    public JsonResult submit(@RequestBody @Valid SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO){
        sysTenantService.submit(sysTenantSubmitAllReqDTO);
	    return JsonResult.ok();
    }



    /**
     * 通过id查询
     * @param tenantId
     * @return
     */
    @GetMapping(value = "/get/{tenantId}")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:update"})
    public JsonResult queryById(@PathVariable(name="tenantId") Long tenantId) {
        SysTenantVO sysTenant = sysTenantService.getTenantById(tenantId);
        return JsonResult.ok(sysTenant);
    }

    /**
     *  编辑
     * @param
     * @return
     */
    @RequestMapping(value = "/update", method = {RequestMethod.PUT, RequestMethod.POST})
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:update"})
    public JsonResult update(@RequestBody @Valid SysTenantSubmitAllReqDTO sysTenantSubmitAllReqDTO){
        JsonResult result = new JsonResult();
        sysTenantService.updateTenantById(sysTenantSubmitAllReqDTO);
        result.success("修改成功!");
        return result;
    }

    /**
     * 初始化资源
     * @param tenantId
     * @return
     */
    @GetMapping("/init/{tenantId}")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:init"})
    public JsonResult init(@PathVariable("tenantId") Long tenantId){
        sysTenantService.initTenantResource(tenantId, getUserName());
        return JsonResult.ok();
    }

    /**
     * 通过id删除
     * @param tenantId, 多个则是逗号拼接的id
     * @return
     */
    @DeleteMapping(value = "/delete/{tenantId}")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:delete","system:tenant:batch-delete"}, mode = SaMode.OR)
    public JsonResult delete(@PathVariable(name="tenantId") String tenantId) {
        sysTenantService.removeTenantById(tenantId);
        return JsonResult.ok("删除成功");
    }


    /**
     * 查询当前用户的所有有效租户 【当前用于vue3版本】
     * @return
     */
    @GetMapping(value = "/getCurrentUserTenant")
    public JsonResult getCurrentUserTenant() {
        JsonResult result = new JsonResult();
        try {
            SysUser sysUser = getUser();
            Long tenantId = sysUser.getTenantId();
            Map<String,Object> map = new HashMap(5);
            List<Long> tenantIdList = new ArrayList<>();
            tenantIdList.add(tenantId);
            // 该方法仅查询有效的租户，如果返回0个就说明所有的租户均无效。
            List<SysTenant> tenantList = sysTenantService.queryEffectiveTenant(tenantIdList);
            map.put("list", tenantList);
            result.add(map);
        } catch(Exception e) {
            log.error(e.getMessage(), e);
            result.setType(JsonResultType.ERROR);
            result.setMessage("查询失败！");
        }
        return result;
    }

    /**
     * 启用或禁用
     * @param isActivate true: 启用， false 禁用
     * @return
     */
    @GetMapping("/isActivate/{tenantId}")
    @SaCheckRole(value = {UserConstants.SYS_SUPER_ROLE_KEY})
    @SaCheckPermission(value = {"system:tenant:stop"})
    public String isActivate(@PathVariable("tenantId") Long tenantId,@Valid @NotNull(message = "启用/禁用状态必需") Boolean isActivate){
        sysTenantService.isActivate(tenantId,isActivate);
        return JsonResult.success();
    }

    /**
     * 获取当前租户剩余可配置资源
     * @return
     */
    @GetMapping("/residualResourcesByTenant")
    public String residualResourcesByTenant(){
        ResidualResourcesVO residualResourcesVO = sysTenantService.residualResourcesByTenant(getTenantId());
        return JsonResult.success(residualResourcesVO);
    }

    /**
     * 资源分配
     * @param sysTenantResourceDTO
     * @return
     */
    @PostMapping("/resource/setting")
    public String resourceSetting(@RequestBody @Validated SysTenantResourceDTO sysTenantResourceDTO){
        sysTenantResourceService.resourceSetting(sysTenantResourceDTO);
        return JsonResult.success();
    }

    /**
     * 获取菜单列表，不包含按钮
     * @return
     */
    @GetMapping("/menuList")
    public String menuList() {
        LambdaQueryWrapper<SysPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ne(SysPermission::getType, GlobalConstants.STATUS_2);
        queryWrapper.eq(SysPermission::getTenantId, getTenantId());
        List<SysPermission> list = sysPermissionService.getBaseMapper().selectList(queryWrapper);
        return JsonResult.success(list);
    }


    /**
     * 菜单授权
     * @param sysTenantMenuAuthDTO
     * @return
     */
    @PostMapping("/menu/auth")
    public String menuAuth(@RequestBody @Validated SysTenantMenuAuthDTO sysTenantMenuAuthDTO){
        sysTenantMenuService.menuAuth(sysTenantMenuAuthDTO);
        return JsonResult.success();
    }

    /**
     * 内置组件列表
     * @param query
     * @return
     */
    @GetMapping("/componentList")
    public JsonResult list(PageQuery query) {
        List<SourceComponent> componentList = sysTenantComponentService.componentList(query);
        return JsonResult.ok(componentList);
    }

}
