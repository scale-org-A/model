package com.ikas.ai.resourcecenter.module.authorization.controller;



import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaMode;
import com.ikas.ai.BaseController;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthSetVO;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.DataAuthorizationReqDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表控制层
 * @author dbh
 * @since 2023-07-07 15:43:51
 */
@RestController
@RequestMapping("/object/authorization")
public class AuthorizationController extends BaseController {

    /**
     * 服务对象
     */
    @Resource
    private AuthorizationService authorizationService;


    /**
     * 新增数据
     * @param authorization 实体对象
     * @return 新增结果
     */
    @PostMapping
    public JsonResult insert(@RequestBody Authorization authorization) {
        return JsonResult.ok(this.authorizationService.save(authorization));
    }

    /**
     * 修改数据
     * @param authorization 实体对象
     * @return 修改结果
     */
    @PutMapping
    public JsonResult update(@RequestBody Authorization authorization) {
        return JsonResult.ok(this.authorizationService.updateById(authorization));
    }
    /**
     * 获取组件/模型/模板/数据集授权详情
     * @param id 主键
     * @return 单条数据
     */
    @GetMapping("/get/{id}")
    @SaCheckPermission(value = {"dataset:manage:auth", "component:manage:auth","model:manage:auth","template:manage:auth"}, mode = SaMode.OR)
    public JsonResult get(@PathVariable(value = "id") Long id) {
        AuthDetailVO authDetailVO = this.authorizationService.getAuthDetailById(id);
        return JsonResult.ok(authDetailVO);
    }

    /**
     * 获取db/api/file/dir/stream授权详情
     * @param id
     * @param type
     * @return
     */
    @GetMapping("/get/{id}/{type}")
    @SaCheckPermission(value = {"data:api:auth", "data:file:auth", "data:dir:auth", "data:stream:auth"}, mode = SaMode.OR)
    public JsonResult get(@PathVariable(value = "id") Long id,@PathVariable(value = "type") String type) {
        AuthSetVO authDetailVO = this.authorizationService.getDataAuthById(id, type);
        return JsonResult.ok(authDetailVO);
    }

    /**
     * 公共授权接口（包括模型，模板，组件，数据集四个模块）
     * @param dataAuthorizationReqDTO
     * @return
     */
    @PostMapping("/setAuth")
    @SaCheckPermission(value = {"data:db:auth","data:api:auth", "data:file:auth", "data:dir:auth", "data:stream:auth","dataset:manage:auth",
            "component:manage:auth","model:manage:auth","template:manage:auth"}, mode = SaMode.OR)
    public JsonResult setAuth(@RequestBody DataAuthorizationReqDTO dataAuthorizationReqDTO){
        String type = dataAuthorizationReqDTO.getType();
        AuthTypeEnum authTypeEnum = BaseEnum.of(AuthTypeEnum.class, type).get();
        switch (authTypeEnum){
            case JDBC:
            case API:
            case FILE:
            case STREAM:
            case DIR:
                //API/文件导入/目录导入/数据流 授权接口
                authorizationService.setDataSourceAuth(dataAuthorizationReqDTO);
                break;
            default:
                //数据集，模型，组件，模板 授权接口
                authorizationService.setAuth(dataAuthorizationReqDTO);
                break;
        }
        return JsonResult.ok();
    }


    /**
     * 获取api/file/dir/stream授权详情
     * @param objectId 业务id
     * @param type 业务类型
     * @return
     */
    @GetMapping("/getAuthScope")
    @ApiOperation(value = "获取授权范围信息")
    @SaCheckPermission(value = {"data:api:auth", "data:file:auth", "data:dir:auth", "data:stream:auth"}, mode = SaMode.OR)
    public JsonResult getAuthScope(@RequestParam Long objectId, @RequestParam String type) {
        return JsonResult.ok(authorizationService.getAuthScope(objectId, type));
    }


    /**
     * 查询当前用户所对应的授权对象集合
     * @return
     */
    @GetMapping("/listMap")
    public JsonResult listByType(){
        SysUser sysUser = getUser();
        Map<AuthTypeEnum,Object> listMap = authorizationService.listMap(sysUser);
        return JsonResult.ok(listMap);
    }

}

