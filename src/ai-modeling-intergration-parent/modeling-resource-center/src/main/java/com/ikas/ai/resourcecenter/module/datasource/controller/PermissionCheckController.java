package com.ikas.ai.resourcecenter.module.datasource.controller;

import cn.hutool.core.lang.Assert;
import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.enums.JsonResultType;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.service.PermissionCheckService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class PermissionCheckController {

    @Resource
    private PermissionCheckService permissionCheckService;


    /**
     * 检查权限
     * @param type
     * @param objectId
     * @return
     */
    @GetMapping("/check/permission/{type}")
    public JsonResult check(@PathVariable("type") String type, Long objectId){
        Assert.notNull(objectId, () -> new BusinessException("objectId 必填"));
        AuthTypeEnum authTypeEnum = BaseEnum.of(AuthTypeEnum.class, type).orElseThrow(() -> new BusinessException("不存在的数据源类型！"));
        Boolean result = permissionCheckService.checkPermission(objectId, authTypeEnum);
        return new JsonResult(JsonResultType.OK, result ? "校验通过" : "您无权查看", result);
    }
}
