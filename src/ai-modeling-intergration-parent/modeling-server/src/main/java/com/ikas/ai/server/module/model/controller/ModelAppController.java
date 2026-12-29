package com.ikas.ai.server.module.model.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.temp.SaTempUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.anno.FromToken;
import com.ikas.ai.anno.Log;
import com.ikas.ai.anno.Pageable;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.enums.LogTypeEnum;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.flow.dto.ModelProcDefVersionDTO;
import com.ikas.ai.server.module.flow.service.FlowService;
import com.ikas.ai.server.module.model.dao.ModelAppDao;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.ModelAppEnableDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppParamsDTO;
import com.ikas.ai.server.module.model.model.dto.WebApiReq;
import com.ikas.ai.server.module.model.service.ModelAppParamsService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 应用中心-应用管理-模型应用api
 */
@RestController
@Slf4j
@RequestMapping("/model/app")
public class ModelAppController {

    @Resource
    private ModelAppService modelAppService;
    @Resource
    private RemoteUserService remoteUserService;

    @Resource
    private FlowService flowService;

    @Resource
    private ModelAppParamsService modelAppParamsService;

    /**
     * 批量启动/停止
     *
     * @param dto 请求参数
     * @return 通用返回
     */
    @PostMapping("/enabled/batch")
    @Log(title = "应用管理",
            function = "批量启用/禁用应用",
            desc = "批量操作应用【{0}】",
            paramExpression = "#dto.modelAppConfig.![id]",
            serviceClass = ModelAppDao.class,
            method = "selectBatchIds",
            enableOperation = true,
            field = "name")
    public JsonResult enabled(@RequestBody ModelAppEnableDTO dto,
                              @FromToken(user = FromToken.User.TOKEN) String token,
                              @FromToken(user = FromToken.User.ID) Long userId,
                              @FromToken(user = FromToken.User.IP) String ip,
                              @FromToken(user = FromToken.User.TENANT_ID) Long tenantId) {
        modelAppService.enabled(dto, ip, token, userId, tenantId);
        return JsonResult.ok();
    }

    /**
     * 批量删除
     *
     * @param app    请求参数
     * @param userId 用户id
     * @return 通用返回
     */
    @DeleteMapping("/batch")
    @Log(
            title = "应用管理",
            function = "批量删除应用",
            desc = "批量删除应用【{0}】",
            paramExpression = "#app.ids",
            serviceClass = ModelAppDao.class,
            method = "selectBatchIds",
            field = "name")
    public JsonResult delete(@RequestBody ModelApp app, @FromToken(user = FromToken.User.ID) Long userId) {
        modelAppService.delete(app.getIds(), userId);
        return JsonResult.ok();
    }

    /**
     * 分页查询
     *
     * @param app 请求参数
     * @return 通用返回
     */
    @GetMapping("/page")
    @Pageable(sortBy = "id", sortType = "desc")
    @SaCheckPermission(value = "model:app:list")
    public JsonResult page(ModelApp app, Date start, Date end) {
        app.setTenantId(LoginHelper.getTenantId());
        return JsonResult.ok(modelAppService.pageInfo(app, start, end));
    }

    /**
     * 查询流程关联的应用
     *
     * @param flowId
     * @return
     */
    @GetMapping("/getAppByFlowId/{flowId}")
    public JsonResult getAppByFlowId(@PathVariable Long flowId) {
        return JsonResult.ok(modelAppService.getAppByFlowId(flowId));
    }

    /**
     * 应用详情
     *
     * @param id id
     * @return 通用返回
     */
    @GetMapping("/appDetail/{id}")
    public JsonResult queryAppById(@PathVariable Long id) {
        return JsonResult.ok(modelAppService.getAppDetail(id));
    }

    /**
     * 流程内容
     *
     * @param appId
     * @return 通用返回
     */
    @GetMapping("/flowContent/{appId}")
    public JsonResult queryFlowContentByAppid(@PathVariable("appId") Long appId) {
        return JsonResult.ok(modelAppService.getFlowContent(appId));
    }

    /**
     * 分页查询状态
     *
     * @param app 请求参数
     * @return 通用返回
     */
    @GetMapping("/pageStatus")
    @Pageable(sortBy = "id", sortType = "desc")
    public JsonResult pageStatus(ModelApp app, Date start, Date end) {
        app.setTenantId(LoginHelper.getTenantId());
        return JsonResult.ok(modelAppService.pageInfoStatus(app, start, end));
    }

    /**
     * 编辑-更新名称
     *
     * @param id id
     * @return 通用返回
     */
    @PostMapping("/rename/{id}")
    @Log(title = "应用管理", function = "修改应用名称", desc = "修改应用名称", paramExpression = "#app.name", logType = LogTypeEnum.UPDATE)
    public JsonResult rename(@PathVariable Long id,
                             @FromToken(user = FromToken.User.ID) Long userId,
                             @RequestBody ModelApp app) {
        modelAppService.rename(id, app.getName(), app.getDesc(), userId);
        return JsonResult.ok();
    }

    /**
     * 定时器启动
     *
     * @param id     id
     * @param config config
     * @return 通用返回
     */
    @PostMapping("/timer/{id}")
    @Log(title = "应用管理", function = "应用设置定时任务", desc = "应用设置定时任务", serviceClass = ModelAppService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult timer(@PathVariable Long id,
                            @RequestBody JSONObject config,
                            @FromToken(user = FromToken.User.TOKEN) String token,
                            @FromToken(user = FromToken.User.ID) Long userId,
                            @FromToken(user = FromToken.User.IP) String ip,
                            @FromToken(user = FromToken.User.TENANT_ID) Long tenantId) {
        config.put("userId", userId);
        config.put("ip", ip);
        config.put("token", token);
        config.put("tenantId", tenantId);
        modelAppService.configTimer(id, config);
        return JsonResult.ok();
    }

    /**
     * 查询调用信息
     *
     * @param id id
     * @return 通用返回
     */
    @GetMapping("/call/info/{id}")
    public JsonResult callInfo(@PathVariable Long id) {
        String url = "/server/model/app/webapi/call/%s";
        return JsonResult.ok(modelAppService.callInfo(id, url));
    }

    /**
     * 外部调用-对外发布的调用接口
     *
     * @param appId appId
     * @param req   method
     * @return 通用返回
     */
    @PostMapping("/webapi/call/{appId}")
    @Log(title = "应用管理", function = "外部调用应用", desc = "外部调用应用", serviceClass = ModelAppDao.class, method = "getByApp", field = "name", paramExpression = "#appId", logType = LogTypeEnum.OTHER)
    public JSONObject call(@RequestBody WebApiReq req,
                           @PathVariable("appId") String appId,
                           @FromToken(user = FromToken.User.ID, source = FromToken.Source.HEAD) Long userId,
                           @FromToken(user = FromToken.User.IP, source = FromToken.Source.HEAD) String ip,
                           @FromToken(user = FromToken.User.TOKEN, source = FromToken.Source.HEAD, required = true) String token,
                           @FromToken(user = FromToken.User.TENANT_ID, source = FromToken.Source.HEAD, required = true) Long tenantId) {
        req.setAppId(appId);
        req.setUserId(userId);
        req.setIp(ip);
        req.setToken(token);
        req.setTenantId(tenantId);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", 200);
        jsonObject.put("message", "success");
        JSON json = modelAppService.call(req);
        jsonObject.put("data", json);
        return jsonObject;
    }

    /**
     * 外部调用-获取token
     *
     * @param username username
     * @param password password
     * @return 通用返回
     */
    @GetMapping("/v1/token")
    public JsonResult getToken(String username, String password, String tenantname) {
        //获取用户信息
        JSONObject userInfo = remoteUserService.loginGetUserInfo(username, password, tenantname);

        //处理错误信息
        String code = userInfo.get("code").toString();
        if (!code.equals("200") && !code.equals("301")) {
            return JsonResult.error(userInfo.get("msg").toString());
        }
        JSONObject sysUserJson = userInfo.getJSONObject("data");
        //用户信息sysUser为空则返回错误
        if (sysUserJson == null) {
            return JsonResult.error("用户不存在，请检查输入参数");
        }

        //获取用户ID、用户名和租户ID
        String userId = (String) sysUserJson.get("id");
        String userName = (String) sysUserJson.get("userName");
        String tenantId = (String) sysUserJson.get("tenantId");

        //用户信息sysUser不为空,根据用户名和租户ID生成一小时的临时token
        String token = SaTempUtil.createToken(userId + "," + userName + "," + tenantId, 60 * 60L);

        //返回token
        return JsonResult.ok(Collections.singletonMap("token", token));
    }


    /**
     * 外部调用-获取静态token
     * 用户-当前登录用户
     * 过期时间-永不过期
     *
     * @return 通用返回
     */
    @GetMapping("/v1/static/token")
    public JsonResult getToken() {
        //获取用户信息
        SysUser loginUser = LoginHelper.getLoginUser();

        //获取用户ID、用户名和租户ID
        String userId = loginUser.getId().toString();
        String userName = loginUser.getUserName();
        String tenantId = loginUser.getTenantId().toString();

        //用户信息sysUser不为空,根据用户名和租户ID生成一小时的临时token
        String token = SaTempUtil.createToken(userId + "," + userName + "," + tenantId, 60 * 60L);

        //返回token
        return JsonResult.ok(Collections.singletonMap("token", token));
    }


    /**
     * 获取所有应用名称
     *
     * @return 通用返回
     */
    @GetMapping("/names")
    public JsonResult allNames() {
        return JsonResult.ok(modelAppService.names());
    }

    /**
     * 获取租户配置
     *
     * @return 资源信息
     */
    @GetMapping("/getListByTenantId")
    public JsonResult getListByTenantId() {
        return JsonResult.ok(modelAppService.getListByTenantId());
    }


    /**
     * 获取租户默认配置
     *
     * @return 资源信息
     */
    @GetMapping("/getDefaultResourceByTenantId")
    public JsonResult getDefaultResourceByTenantId() {
        return JsonResult.ok(modelAppService.getDefaultResourceByTenantId());
    }

    /**
     * 标记为正式运行
     *
     * @return 资源信息
     */
    @PostMapping("/updateIsOfficial")
    @Log(title = "应用管理", function = "标记应用为正式运行", desc = "标记应用为正式运行", serviceClass = ModelAppService.class, method = "getById", field = "name", paramExpression = "#id", logType = LogTypeEnum.UPDATE)
    public JsonResult updateIsOfficial(@RequestParam(value = "id", required = true) Long id,
                                       @RequestParam(value = "isOfficial", required = true) Boolean isOfficial) {
        return JsonResult.ok(modelAppService.updateIsOfficial(id, isOfficial));
    }

    /**
     * 停止应用(批处理和同步处理应用)某个实例
     *
     * @return
     */
    @PostMapping("/stopPublishFlowInstance/{appId}/{flowInstanceId}")
    @Log(
            title = "应用管理",
            function = "停止应用(批处理和同步处理应用)实例",
            desc = "停止应用(批处理和同步处理应用)实例: 应用《{0}》, 实例《{1}》",
            serviceClass = {ModelAppService.class, ModelAppService.class},
            method = {"getById", "getDef"},
            field = {"name", "name"},
            paramExpression = {"#modelProcDefId", "#nodeInstanceId"},
            logType = LogTypeEnum.UPDATE
    )
    public JsonResult stopPublishFlowInstance(@PathVariable("appId") Long appId, @PathVariable("flowInstanceId") Long flowInstanceId) {
        ModelApp modelApp = modelAppService.getById(appId);
        flowService.stopPublishFlow(modelApp.getFlowId(), flowInstanceId);
        return JsonResult.ok();
    }

    /**
     * 使用流程版本切换应用
     *
     * @param appId                 应用id
     * @param modelProcDefVersionId 流程版本id
     * @return
     */
    @PostMapping("/exchangeVersion/{appId}/{modelProcDefVersionId}")
    public JsonResult exchangeVersion(@PathVariable("appId") Long appId, @PathVariable("modelProcDefVersionId") Long modelProcDefVersionId) {
        return JsonResult.ok(modelAppService.exchangeVersion(appId, modelProcDefVersionId));
    }

    /**
     * 保存并且使用流程版本切换应用
     *
     * @param appId 应用id
     * @return
     */
    @PostMapping("/saveAndExchangeProcDefVersion/{appId}")
    @Log(title = "应用管理", function = "更新应用版本", desc = "更新应用版本，应用【{0}】，版本【{1}】", serviceClass = {ModelAppDao.class, Void.class},
            method = {"getByAppId", ""}, field = {"name", "versionName"}, paramExpression = {"#appId", "#modelProcDefVersionDTO.versionName"}, logType = LogTypeEnum.UPDATE)
    public JsonResult saveAndExchangeProcDefVersion(@PathVariable("appId") Long appId, @RequestBody ModelProcDefVersionDTO modelProcDefVersionDTO) {
        return JsonResult.ok(modelAppService.saveAndExchangeProcDefVersion(appId, modelProcDefVersionDTO));
    }

    /**
     * 更新应用持久化流程参数
     *
     * @param modelAppParamsDTOs
     * @return
     */
    @PostMapping("/updateModelAppParams")
    @Log(title = "应用管理", function = "更新应用持久化流程参数", desc = "更新应用持久化流程参数", logType = LogTypeEnum.UPDATE)
    public JsonResult updateModelAppParams(@RequestBody List<ModelAppParamsDTO> modelAppParamsDTOs) {
        modelAppParamsService.update(modelAppParamsDTOs);
        return JsonResult.ok();
    }

    /**
     * 获取应用的流程参数
     *
     * @param appId
     * @return
     */
    @GetMapping("/getModelAppParamsByAppId/{appId}")
    public JsonResult getModelAppParamsByAppId(@PathVariable("appId") Long appId) {
        return JsonResult.ok(modelAppParamsService.getModelAppParamsByAppId(appId));
    }
}
