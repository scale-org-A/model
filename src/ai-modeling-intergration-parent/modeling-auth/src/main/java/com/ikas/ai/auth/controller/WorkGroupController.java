package com.ikas.ai.auth.controller;


import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.lang.Assert;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.dto.UserGroupDTO;
import com.ikas.ai.auth.model.dto.WorkGroupAddDTO;
import com.ikas.ai.auth.model.dto.WorkGroupUpdateDTO;
import com.ikas.ai.auth.model.vo.WorkGroupDetailVO;
import com.ikas.ai.auth.service.WorkGroupService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.model.WorkGroupUser;
import com.ikas.ai.handle.JsonResult;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * 工作组表(WorkGroup)表控制层
 *
 * @author makejava
 * @since 2023-07-04 17:15:45
 */
@RestController
@RequestMapping("/work/group")
public class WorkGroupController extends BaseController {
    /**
     * 服务对象
     */
    @Resource
    private WorkGroupService workGroupService;

    /**
     * 分页查询所有数据
     * @param workGroup 查询实体
     * @return 所有数据
     */
    @GetMapping("/page")
    @Pageable
    @SaCheckPermission(value = "system:group:list")
    public JsonResult pageQuery(WorkGroup workGroup) {
        return JsonResult.ok(this.workGroupService.pageQuery(workGroup));
    }

    /**
     * 获取所有组下拉列表
     * @return
     */
    @GetMapping("/selectAll")
    public String selectAll(){
        List<WorkGroup> list = workGroupService.selectAll(getTenantId());
        return JsonResult.success(list);
    }

    /**
     * 通过主键查询单条数据
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("/get/{id}")
    @SaCheckPermission(value = "system:group:update")
    public JsonResult selectOne(@PathVariable Serializable id) {
        WorkGroupDetailVO workGroupDetailVO = this.workGroupService.getWorkGroupById(id);
        return JsonResult.ok(workGroupDetailVO);
    }

    /**
     * 通过主键查询单条数据
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("/getById")
    @SaCheckPermission(value = "system:group:update")
    public JsonResult getById(@RequestParam Long id) {
        return JsonResult.ok(this.workGroupService.getById(id));
    }

    /**
     * 新增数据
     * @param workGroupAddDTO 实体对象
     * @return 新增结果
     */
    @PostMapping("/save")
    @SaCheckPermission(value = "system:group:add")
    public JsonResult insert(@RequestBody @Valid WorkGroupAddDTO workGroupAddDTO) {
        workGroupAddDTO.setTenantId(getTenantId());
        this.workGroupService.saveWorkGroup(workGroupAddDTO);
        return JsonResult.ok();
    }

    /**
     * 修改数据
     * @param workGroupUpdateDTO 实体对象
     * @return 修改结果
     */
    @PutMapping("/update")
    @SaCheckPermission(value = "system:group:update")
    public JsonResult update(@RequestBody @Valid WorkGroupUpdateDTO workGroupUpdateDTO) {
        workGroupUpdateDTO.setTenantId(getTenantId());
        this.workGroupService.updateWorkGroupById(workGroupUpdateDTO);
        return JsonResult.ok();
    }

    /**
     * 删除数据
     * @param idList 主键结合
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @SaCheckPermission(value = {"system:group:delete","system:group:batch-delete"},mode = SaMode.OR)
    public JsonResult delete(@RequestParam(name = "idList") List<Long> idList) {
        this.workGroupService.removeGroupByIds(idList);
        return JsonResult.ok();
    }

    /**
     * 启用/停用接口
     * @param id
     * @return
     */
    @GetMapping("/isActive/{id}")
    @SaCheckPermission(value = "system:group:stop")
    public JsonResult isActive(@PathVariable("id") Long id, boolean isActive){
        WorkGroup workGroup = workGroupService.getById(id);
        Assert.notNull(workGroup,"数据不存在");
        workGroup.setStatus(isActive? GlobalConstants.STATUS_1 : GlobalConstants.STATUS_0);
        workGroupService.isActive(workGroup);
        return JsonResult.ok();
    }

    /**
     * 部门批量关联用户设置
     * @return
     */
    @PostMapping("/setGroupUser")
    @SaCheckPermission(value = "system:group:link-user")
    public String setGroupUser(@RequestBody @Valid UserGroupDTO userGroupDTO){
        workGroupService.setGroupUser(userGroupDTO);
        return JsonResult.success();
    }

    /**
     * 获取工作组下的用户列表
     * @param id
     * @return
     */
    @GetMapping("/getUserListByGroupId/{id}")
    public JsonResult getUserListByGroupId(@PathVariable("id") Long id){
        List<WorkGroupUser> list = workGroupService.getUserListByGroupId(id);
        return JsonResult.ok(list);
    }
}

