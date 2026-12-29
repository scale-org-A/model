package com.ikas.ai.auth.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.dto.SysUserReqDTO;
import com.ikas.ai.auth.model.dto.UserGroupDTO;
import com.ikas.ai.auth.model.dto.UserListReqDTO;
import com.ikas.ai.auth.model.dto.UserRoleReqDTO;
import com.ikas.ai.auth.model.vo.SysUserVO;
import com.ikas.ai.auth.service.SysRoleService;
import com.ikas.ai.auth.service.SysTenantService;
import com.ikas.ai.auth.service.SysUserService;
import com.ikas.ai.auth.service.WorkGroupService;
import com.ikas.ai.common.constant.TokenConstants;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.*;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户管理类
 *
 * @author deng.baohui
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/sys/user")
public class SysUserController extends BaseController {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysRoleService sysRoleService;
    @Resource
    private SysTenantService sysTenantService;
    @Resource
    private WorkGroupService workGroupService;


    /**
     * 用户管理分页查询
     * @return
     * @ColumnCheck(value = COLUMN_NAMES) String sortColumnName
     */
    @GetMapping("/page")
    @SaCheckPermission(value = {"system:user:userList", "system:user:list"}, mode = SaMode.OR)
    public String pageQueryUserList(UserListReqDTO userListReqDTO) {
        PageUtil.configPageHelper(userListReqDTO.getPage(), userListReqDTO.getSize(), null, null, "id", "desc");
        //非管理员只能看自己创建的
        List<SysUserVO> users = sysUserService.pageQuery(userListReqDTO);
        PageInfo<SysUserVO> pageInfo = new PageInfo<>(users);
        return JsonResult.success(pageInfo);
    }

    /**
     * 用户下拉框
     * @return
     * @ColumnCheck(value = COLUMN_NAMES) String sortColumnName
     */
    @GetMapping("/list")
    public String userList(UserListReqDTO userListReqDTO) {
        PageUtil.configPageHelper(userListReqDTO.getPage(), 100, null, null, "id", "desc");
        //非管理员只能看自己创建的
        List<SysUserVO> users = sysUserService.pageQuery(userListReqDTO);
        PageInfo<SysUserVO> pageInfo = new PageInfo<>(users);
        return JsonResult.success(pageInfo);
    }

    /**
     * 根据角色id查询与当前角色没有绑定的用户列表
     * @param roleId
     * @param queryParam
     * @param status
     * @return
     */
    @Pageable
    @GetMapping("/pageQueryByRoleId")
    public JsonResult pageQueryByRoleId(@RequestParam(value = "roleId") String roleId,
                                   @RequestParam(value = "queryParam", required = false) String queryParam,
                                   @RequestParam(value = "status", required = false) Integer status){
        List<SysUserVO> list = sysUserService.pageQueryByRoleId(roleId,queryParam,status);
        return JsonResult.ok(list);
    }

    /**
     * 查询当前租户下所有的用户
     * @return
     */
    @GetMapping("/queryAllUserByTenant")
    public JsonResult queryAllUserByTenant() {
        List<SysUserVO> list = sysUserService.queryAllUserByTenant(LoginHelper.getLoginUser().getTenantId());
        return JsonResult.ok(list);
    }


    /**
     * 查询所有未禁用的用户账号及姓名
     * @return
     */
    @GetMapping("/selectAll")
    public String selectAll() {
        List<JSONObject> userList = sysUserService.getUserList();
        return JsonResult.success(userList);
    }

    /**
     * 保存或修改用户信息
     * @param sysUserReqDTO
     * @return
     */
    @PostMapping("/update")
    @SaCheckPermission(value = {"system:user:add", "system:user:update"}, mode = SaMode.OR)
    public String updateOrSaveUser(@RequestBody SysUserReqDTO sysUserReqDTO) {
        Long userId = sysUserReqDTO.getId();
        //查询新用户名是否被占用
        SysUser sysUser = sysUserService.getUserByUserName(sysUserReqDTO.getUserName());
        //更新操作
        if (userId != null) {
            Assert.notNull(sysUser, () -> new BusinessException("未查询到用户: " + sysUserReqDTO.getUserName()));
            Assert.isTrue(userId.equals(sysUser.getId()), () -> new BusinessException("用户名已被占用"));
            sysUserService.updateUser(sysUserReqDTO);
            //关联用户与用户组
            if(sysUserReqDTO.getGroupId() != null){
                UserGroupDTO userGroupDTO = new UserGroupDTO();
                userGroupDTO.setGroupId(sysUserReqDTO.getGroupId());
                List<Long> list = ArrayUtil.getList(userId);
                userGroupDTO.setUserIds(list);
                workGroupService.setGroupUser(userGroupDTO);
            }
        } else {
            //新增用户操作
            Assert.isNull(sysUser, () -> new BusinessException("用户名已被占用"));
            sysUser = SysUser.builder().build();
            BeanUtil.copyProperties(sysUserReqDTO , sysUser);
            sysUserService.saveUser(sysUser);

            if(sysUserReqDTO.getGroupId() != null){
                UserGroupDTO userGroupDTO = new UserGroupDTO();
                userGroupDTO.setGroupId(sysUserReqDTO.getGroupId());
                List<SysUser> list = ArrayUtil.getList(sysUser);
                userGroupDTO.setUsers(list);
                workGroupService.setGroupUser(userGroupDTO);
            }
        }
        return JsonResult.success("操作用户成功");
    }

    /**
     * 获取用户信息
     * @return
     */
    @GetMapping("/userInfo")
    public String getUserInfo() {
        SysUser sysUser =  sysUserService.getUserInfo(getUserName());
        sysUser.setSalt(null);
        sysUser.setPassword(null);
        return JsonResult.success(sysUser);
    }

    /**
     * 获取用户信息（需要验证密码）
     * @param username 用户名
     * @param password 密码
     * @param tenantname 租户名
     * @return
     */
    @GetMapping("/get/loginGetUserInfo")
    public String loginGetUserInfo(@RequestParam("username") String username, @RequestParam("password") String password,@RequestParam("tenantname") String tenantname) {
        //根据租户名查询租户id
        SysTenant tenant = sysTenantService.getTenantByName(tenantname);

        //根据用户名和租户ID查询用户信息
        SysUser sysUser = sysUserService.getLoginUser(username, tenant.getId());
        //验证密码
        Assert.notNull(sysUser,"用户不存在");
        String passwordEncode = PasswordUtil.encrypt(sysUser.getTenantId() + "_" + username, EncryptUtil.md5(password), sysUser.getSalt());
        Assert.isTrue(passwordEncode.equals(sysUser.getPassword()),"密码错误");
        return JsonResult.success(sysUser);
    }

    /**
     * 获取用户信息
     * @param username 用户名
     * @return
     */
    @GetMapping("/get/userInfo")
    public String getUserInfo(@RequestParam("username") String username, @RequestParam("tenantid") Long tenantid) {
        //根据用户名和租户ID查询用户信息
        SysUser sysUser = sysUserService.getLoginUser(username, tenantid);
        //验证密码
        Assert.notNull(sysUser,"用户不存在");
        return JsonResult.success(sysUser);
    }

    /**
     * 通过id查询用户信息
     * @param id
     * @return
     */
    @GetMapping("/get/{id}")
    @SaCheckPermission(value = {"system:user:update"})
    public String get(@PathVariable("id") Long id) {
        SysUser sysUser = sysUserService.getUserById(id);
        sysUser.setPassword(null);
        return JsonResult.success(sysUser);
    }

    /**
     * 通过id查询用户信息
     * @param id 用户id
     * @return JsonResult
     */
    @GetMapping("/getById")
    public JsonResult getById(@RequestParam Long id) {
        return JsonResult.ok(sysUserService.getById(id));
    }

    /**
     * 获取角色列表
     * @return
     */
    @GetMapping("/roleList")
    public String roleList() {
        List<SysRole> sysRoles = sysRoleService.list();
        return JsonResult.success(sysRoles);
    }

    /**
     * 根据用户id获取用户角色
     * @param userId 用户id
     * @return
     */
    @GetMapping("/roleList/{id}")
    public String roleListById(@PathVariable("id") Long userId) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        List<SysRole> sysRoles = sysRoleService.getRoleListByUserId(getTenantId(), userId);
        jsonResult.add(sysRoles);
        return jsonResult.toJSON();
    }

    /**
     * 启用/禁用用户, true：是， false：否
     * @param userId
     * @return
     */
    @GetMapping("/isActive/{userId}")
    @SaCheckPermission(value = "system:user:stop")
    public JsonResult isActive(@PathVariable("userId") Long userId, Boolean state){
        sysUserService.isActive(userId, state);
        return JsonResult.ok();
    }

    /**
     * 删除用户
     * @param id
     * @return
     */
    @DeleteMapping("/delete/{id}")
    @SaCheckPermission(value = {"system:user:delete"})
    public String delete(@PathVariable("id") String id) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        SysUser sysUser = sysUserService.getById(id);
        Assert.notNull(sysUser,"用户不存在");
        Assert.isFalse(TokenConstants.ADMIN.equals(sysUser.getUserName()) ,"禁止删除root用户");
        sysUserService.deleteUsers(getTenantId(), id);
        return jsonResult.toJSON();
    }

    /**
     * 批量删除用户
     * @param userIds
     * @return
     */
    @DeleteMapping("/batchDelete")
    @SaCheckPermission(value = {"system:user:batch-delete"})
    public String batchDelete(@RequestParam List<Long> userIds){
        List<SysUser> sysUsers = sysUserService.getBaseMapper().selectBatchIds(userIds);
        if(sysUsers.isEmpty()){
            return JsonResult.success();
        }
        List<String> stringList = sysUsers.stream().map(SysUser::getUserName).collect(Collectors.toList());
        if(stringList.contains(TokenConstants.ADMIN)){
            throw new BusinessException("禁止删除root用户");
        }
        sysUserService.batchDelete(userIds, getTenantId());
        return JsonResult.success();
    }

    /**
     * 批量设置用户角色
     * @param userRoleReqDTO
     * @return
     */
    @PostMapping("/setUserRole")
    public String setUserRole(@RequestBody UserRoleReqDTO userRoleReqDTO) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        userRoleReqDTO.setTenantId(getTenantId());
        sysUserService.setUserRole(userRoleReqDTO);
        return jsonResult.toJSON();
    }

    /**
     * 重置密码
     * @return
     */
    @GetMapping("/{userId}/resetPwd")
    @SaCheckPermission(value = "system:user:reset-password")
    public String resetPwd(@PathVariable("userId") Long userId, String password, String uuid){
        Assert.notBlank(password, "密码必需");
        sysUserService.resetPwd(userId, password, uuid);
        return JsonResult.success();
    }

    /**
     * 修改用户密码
     * @param oldpwd 原始密码
     * @param newpwd 新密码
     * @param uuid 公钥uuid
     * @return
     */
    @GetMapping("/updatePassword")
    public String updatePassword(String oldpwd,String newpwd, String uuid){
        sysUserService.updatePassword(oldpwd, newpwd, uuid);
        return JsonResult.success();
    }


    /**
     * 修改用户信息
     * @param sysUserReqDTO
     * @return
     */
    @PostMapping("/setUserInfo")
    //@SaCheckPermission(value = {"system:user:update"})
    public String setUserInfo(@RequestBody SysUserReqDTO sysUserReqDTO) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        sysUserService.setUserInfo(sysUserReqDTO);
        return jsonResult.toJSON();
    }

    @GetMapping("/nameMap")
    public String nameMap(@RequestParam("userIds") Set<Long> userIds){
        Map<Long, String> map = sysUserService.nameMap(userIds);
        return JsonResult.success(map);
    }

    @GetMapping("/tenantIdMap")
    public String tenantIdMap(@RequestParam("userIds") Set<Long> userIds){
        Map<Long,Long> map = sysUserService.tenantIdMap(userIds);
        return JsonResult.success(map);
    }

    /**
     * 根据id查询realName，roleName, workName
     * @param userIds 用户id 信息
     * @param roleIds 角色id 信息
     * @param groupIds 工作组id 信息
     * @return JsonResult
     */
    @GetMapping("/getAuthOfNameInfo")
    public JsonResult getAuthOfNameInfo(@RequestParam List<Long> userIds,
                                        @RequestParam List<Long> roleIds,
                                        @RequestParam List<Long> groupIds) {
        HashMap<String, List<String>> map =
                sysUserService.getAuthOfNameInfo(userIds, roleIds, groupIds);
        return JsonResult.ok(map);
    }


    /**
     * 上传头像图片
     * @return
     */
    @PostMapping("/upload/avatar")
    public String uploadAvatar(@RequestParam("file") MultipartFile file) {
        JsonResult jsonResult = new JsonResult(JsonResultType.OK);
        String realPath = sysUserService.uploadAvatar(file);
        //更新用户头像字段
        SysUser sysUser = getUser();
        sysUser.setAvatar(realPath);
        sysUserService.updateUserAvatar(sysUser);
        jsonResult.add(realPath);
        jsonResult.setMessage("上传成功");
        return jsonResult.toJSON();
    }

    /**
     * 根据用户id，获取用户真实姓名，多个用户id用逗号拼接
     * @param id
     * @return
     */
    @GetMapping("/getRealNameById/{id}")
    public JsonResult getRealNameById(@PathVariable("id") String id){
        Set<String> realName = new HashSet<>();
        if(id.indexOf(",") == -1){
            SysUser sysUser = sysUserService.getById(id);
            realName.add(sysUser != null? sysUser.getRealName():"");
        }else{
            String[] split = id.split(",");
            List<String> asList = Arrays.asList(split);
            List<SysUser> userList = sysUserService.getBaseMapper().selectBatchIds(asList);
            if(!CollectionUtil.isEmpty(userList)) {
                realName.addAll(userList.stream().map(sysUser -> sysUser.getRealName()).collect(Collectors.toList()));
            }
        }
        return JsonResult.ok(realName.stream().collect(Collectors.joining(",")));
    }

}
