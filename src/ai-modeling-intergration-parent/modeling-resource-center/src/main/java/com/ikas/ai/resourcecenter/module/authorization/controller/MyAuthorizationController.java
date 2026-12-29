package com.ikas.ai.resourcecenter.module.authorization.controller;


import com.github.pagehelper.PageInfo;
import com.ikas.ai.BaseController;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizationDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.MyAuthorizedDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationRecordsVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizationResultVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.MyAuthorizedVO;
import com.ikas.ai.resourcecenter.module.authorization.service.MyAuthorizationService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 我的授权管理
 * @author dbh
 */
@RestController
@RequestMapping("/my/authorization")
public class MyAuthorizationController extends BaseController {

    @Resource
    private MyAuthorizationService myAuthorizationService;


    /**
     * 我授权的权限列表
     * @return
     */
    @GetMapping("/list")
    public JsonResult list(MyAuthorizationDTO myAuthorizationDTO){
        myAuthorizationDTO.setUserName(getUserName());
        myAuthorizationDTO.setTenantId(getTenantId());
        List<MyAuthorizationResultVO> list = myAuthorizationService.list(myAuthorizationDTO);
        PageInfo pageInfo = new PageInfo(list);
        return JsonResult.ok(pageInfo);
    }

    /**
     * @param objectId 对象id
     * @return
     */
    @GetMapping("/records")
    public JsonResult records(Long objectId, String type){
        List<MyAuthorizationRecordsVO> list = myAuthorizationService.records(objectId, type);
        return JsonResult.ok(list);
    }

    /**
     * 我被授权的权限列表
     * @return
     */
    @GetMapping("/list/authorized")
    public JsonResult listAuthorized(MyAuthorizedDTO myAuthorizedDTO){
        myAuthorizedDTO.setUserName(getUserName());
        myAuthorizedDTO.setTenantId(getTenantId());
        List<MyAuthorizedVO> list = myAuthorizationService.listAuthorized(myAuthorizedDTO);
        PageInfo<MyAuthorizedVO> page = new PageInfo<>(list);
        return JsonResult.ok(page);
    }


}
