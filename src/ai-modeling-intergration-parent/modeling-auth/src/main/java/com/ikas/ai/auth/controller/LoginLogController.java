package com.ikas.ai.auth.controller;

import com.ikas.ai.BaseController;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.auth.model.LoginLog;
import com.ikas.ai.auth.service.LoginLogService;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;


/**
 * @version V1.0
 * @title: 登陆日志控制器
 * @description: 登陆日志控制器
 * @author: sys * @date: 2018-09-28 11:35:45
 * @copyright: 2018 www.sunseagear.com Inc. All rights reserved.
 */

@RestController
@RequestMapping("/sys/login/log")
public class LoginLogController extends BaseController {

    @Autowired
    private LoginLogService loginLogService;


    /**
     * 根据页码和每页记录数，以及查询条件动态加载数据
     * @param loginLog
     * @throws IOException
     */
    @GetMapping(value = "/list")
    @Pageable
    public String list(LoginLog loginLog) {
        // 预处理
        List<LoginLog> pageBean =  loginLogService.selectPage(loginLog);
        return JsonResult.success(pageBean);
    }

    /**
     * 删除数据
     * @param id
     * @return
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") String id) {
        loginLogService.removeById(id);
        return JsonResult.success("删除成功");
    }

    /**
     * 批量删除
     * @param ids
     * @return
     */
    @PostMapping("/batch/delete")
    public String batchDelete(@RequestParam("ids") String[] ids) {
        List<Serializable> idList = java.util.Arrays.asList(ids);
        loginLogService.removeByIds(idList);
        return JsonResult.success("删除成功");
    }

}
