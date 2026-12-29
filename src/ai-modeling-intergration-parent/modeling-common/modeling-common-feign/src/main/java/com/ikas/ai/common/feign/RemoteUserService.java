package com.ikas.ai.common.feign;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.ServiceNameConstants;
import com.ikas.ai.common.feign.factory.RemoteUserFallbackFactory;
import com.ikas.ai.common.feign.interceptor.FeignInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;


/**
 * 用户服务
 * @author dbh
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.AUTH_SERVICE, configuration = {FeignInterceptor.class}, fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserService {
    /**
     * 通过用户名查询用户信息
     * @return 结果
     */
    @GetMapping("/sys/user/userInfo")
    JSONObject getUserInfo();

    /**
     * 获取用户信息
     * @param username 用户名
     * @param password 密码
     * @param tenantname 租户名
     * @return
     */
    @GetMapping("/sys/user/get/loginGetUserInfo")
    JSONObject loginGetUserInfo(@RequestParam("username") String username, @RequestParam("password") String password,@RequestParam("tenantname") String tenantname);


    /**
     * 获取用户信息
     * @param username 用户名
     * @return
     */
    @GetMapping("/sys/user/get/userInfo")
    JSONObject getUserInfo(@RequestParam("username") String username, @RequestParam("tenantid") Long tenantid);


    /**
     * 注册用户信息
     * @return 结果
     */
    @PostMapping("/auth/register")
    JSONObject registerUserInfo(@RequestBody JSONObject jsonObject);


    @GetMapping("/sys/user/nameMap")
    JSONObject nameMap(@RequestParam(name = "userIds") Set<Long> userIds);

    @GetMapping("/sys/user/tenantIdMap")
    JSONObject tenantIdMap(@RequestParam(name ="userIds")Set<Long> userIds);

    /**
     * 通过userId获取用户信息
     * @param id
     * @return
     */
    @GetMapping("/sys/user/getRealNameById/{id}")
    JSONObject getRealNameById(@PathVariable(name ="id") String id);

    @GetMapping("/sys/user/get/{id}")
    JSONObject getUserById(@PathVariable(name ="id") Long id);

    /**
     * 根据角色id查询角色信息
     * @param id
     * @return
     */
    @GetMapping("/sys/role/getRoleNameById/{id}")
    JSONObject getRoleNameById(@PathVariable(name ="id") String id);

    @GetMapping("/sys/role/get/{id}")
    JSONObject getRoleById(@PathVariable(name ="id") Long id);

    /**
     * 根据工作组id获取工作组信息
     * @param id 用户id
     * @return
     */
    @GetMapping("/work/group/getById")
    JSONObject getWorkGroupById(@RequestParam(name ="id") Long id);

    /**
     * 根据工作组id获取工作组信息
     * @param userIds 用户id
     * @param roleIds 用户id
     * @param groupIds 用户id
     * @return JSONObject
     */
    @GetMapping("/sys/user/getAuthOfNameInfo")
    JSONObject getAuthOfNameInfo(@RequestParam(name ="userIds") List<Long> userIds,
                                 @RequestParam(name ="roleIds") List<Long> roleIds,
                                 @RequestParam(name ="groupIds") List<Long> groupIds);

    /**
     * 根据用户id查询角色列表
     * @param userId
     * @return
     */
    @GetMapping("/sys/role/getRoleListByUserId/{userId}")
    JSONObject getRoleListByUserId(@PathVariable("userId") Long userId);
}
