package com.ikas.ai.common.feign.factory;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.feign.RemoteUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;


/**
 * 用户服务降级处理
 * @author dbh
 */
@Component
public class RemoteUserFallbackFactory implements FallbackFactory<RemoteUserService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteUserFallbackFactory.class);

    @Override
    public RemoteUserService create(Throwable throwable) {
        log.error("用户服务调用失败:{}", throwable.getMessage());
        return new RemoteUserService() {
            @Override
            public JSONObject getUserInfo() {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取用户失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject loginGetUserInfo(String username, String password, String tenantname) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取用户失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getUserInfo(String username, Long tenantid) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取用户失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject registerUserInfo(JSONObject json) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","注册用户失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject nameMap(Set<Long> userIds) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject tenantIdMap(Set<Long> userIds) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getRealNameById(String id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getUserById(Long userId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg", "失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getRoleNameById(String id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getRoleById(Long id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg", "失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getWorkGroupById(Long id) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取工作组信息失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getAuthOfNameInfo(List<Long> userIds,
                                                List<Long> roleIds,
                                                List<Long> groupIds) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取授权范围名称信息失败:" + throwable.getMessage());
                return jsonObject;
            }

            @Override
            public JSONObject getRoleListByUserId(Long userId) {
                JSONObject jsonObject = new JSONObject(true);
                jsonObject.put("code", 500);
                jsonObject.put("msg","获取授权范围名称信息失败:" + throwable.getMessage());
                return jsonObject;
            }


        };
    }
}
