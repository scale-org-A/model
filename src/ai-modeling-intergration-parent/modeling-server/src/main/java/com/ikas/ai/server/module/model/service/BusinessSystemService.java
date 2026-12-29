package com.ikas.ai.server.module.model.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.ObjectUtil;
import com.ikas.ai.common.utils.PageUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.model.dao.BusinessSystemDao;
import com.ikas.ai.server.module.model.model.BusinessSystem;
import com.ikas.ai.server.module.model.model.BusinessSystemApp;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.BusinessSystemPageDto;
import com.ikas.ai.server.module.model.model.dto.ModelAppPageDto;
import com.ikas.ai.server.module.project.service.ModelProjectService;
import org.dom4j.rule.Mode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: wang.qining
 * @date: 2023/10/23 16:07
 */
@Service
public class BusinessSystemService extends ServiceImpl<BusinessSystemDao, BusinessSystem>
        implements IService<BusinessSystem> {

    @Resource
    private BusinessSystemAppService businessSystemAppService;
    @Resource
    private ModelAppService modelAppService;
    @Resource
    private RemoteUserService remoteUserService;
    @Resource
    private ModelProcDefService modelProcDefService;
    @Resource
    private ModelProjectService modelProjectService;

    public PageInfo<BusinessSystem> pageList(BusinessSystemPageDto dto) {
        Long tenantId = LoginHelper.getTenantId();
        LambdaQueryChainWrapper<BusinessSystem> wrapper = lambdaQuery().
                like(StringUtil.isNotBlank(dto.getName()), BusinessSystem::getName, dto.getName())
                .eq(BusinessSystem::getTenantId, tenantId);
        PageMethod.startPage(dto.getPageNum(), dto.getPageSize());
        StringBuilder orderBySb = new StringBuilder();
        if ("updateTime".equals(dto.getOrderByProp())) {
            orderBySb.append("is_top DESC, ").append("update_time ").append(dto.getSortMode());
            PageMethod.orderBy(orderBySb.toString());
        } else if ("name".equals(dto.getOrderByProp())) {
            orderBySb.append("is_top DESC, ").append("name ").append(dto.getSortMode());
            PageMethod.orderBy(orderBySb.toString());
        }
        List<BusinessSystem> list = wrapper.list();
        for (BusinessSystem businessSystem : list) {
            QueryWrapper<BusinessSystemApp> queryWrapper = new QueryWrapper<>();
            BusinessSystemApp businessSystemApp = new BusinessSystemApp();
            businessSystemApp.setBusinessSystemId(businessSystem.getId());
            queryWrapper.setEntity(businessSystemApp);
            int count = businessSystemAppService.count(queryWrapper);
            businessSystem.setAppCount(count);
        }
        return new PageInfo<>(list);
    }

    public void addApps(Long id, Integer type, List<Long> appIds) {
        BusinessSystemApp entity = new BusinessSystemApp();
        entity.setBusinessSystemId(id);
        entity.setType(type);
        QueryWrapper<BusinessSystemApp> queryWrapper = new QueryWrapper<>();
        queryWrapper.setEntity(entity);
        businessSystemAppService.remove(queryWrapper);
        List<BusinessSystemApp> list = new ArrayList<>();
        appIds.forEach(appId -> {
            BusinessSystemApp businessSystemApp = new BusinessSystemApp();
            businessSystemApp.setBusinessSystemId(id);
            businessSystemApp.setAppId(appId);
            businessSystemApp.setType(type);
            list.add(businessSystemApp);
        });
        businessSystemAppService.saveBatch(list);
    }

    public void deleteApps(Long id, List<Long> appIds) {
        appIds.forEach(appId -> {
            QueryWrapper<BusinessSystemApp> wrapper = new QueryWrapper<>();
            BusinessSystemApp businessSystemApp = new BusinessSystemApp();
            businessSystemApp.setBusinessSystemId(id);
            businessSystemApp.setAppId(appId);
            wrapper.setEntity(businessSystemApp);
            businessSystemAppService.remove(wrapper);
        });
    }

    /**
     * 删除业务系统关联的所有应用记录
     *
     * @param appIds
     */
    public void deleteApps(List<Long> appIds) {
        LambdaQueryWrapper<BusinessSystemApp> wrapper = new LambdaQueryWrapper();
        wrapper.in(BusinessSystemApp::getAppId, appIds);
        businessSystemAppService.remove(wrapper);
    }

    public PageInfo<ModelApp> getAppPage(Long id, ModelAppPageDto dto) {
        QueryWrapper<BusinessSystemApp> wrapper = new QueryWrapper<>();
        BusinessSystemApp businessSystemApp = new BusinessSystemApp();
        businessSystemApp.setBusinessSystemId(id);
        wrapper.setEntity(businessSystemApp);
        List<BusinessSystemApp> list = businessSystemAppService.list(wrapper);
        List<ModelApp> appList = new ArrayList<>();
        list.forEach(item -> {
            QueryWrapper<ModelApp> appQueryWrapper = new QueryWrapper<>();
            ModelApp entity = new ModelApp();
            entity.setId(item.getAppId());
            appQueryWrapper.eq("id", item.getAppId());
            if (StringUtil.isNotBlank(dto.getName()))
                appQueryWrapper.like("name", dto.getName());
            if (!ObjectUtil.isNull(dto.getType()))
                appQueryWrapper.eq("type", dto.getType());
            appList.addAll(modelAppService.list(appQueryWrapper));
        });

        if (appList.size() == 0) {
            return new PageInfo<>();
        }
        // 获取id
        Set<Long> projectIds = new HashSet<>();
        Set<Long> flowIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        appList.forEach(app -> {
            projectIds.add(app.getProjectId());
            flowIds.add(app.getFlowId());
            userIds.add(app.getCreator());
        });

        // 组装其他信息
        Map<Long, String> projName = modelProjectService.nameMap(projectIds);
        Map<Long, String> flowName = modelProcDefService.nameMap(flowIds);
        JSONObject jsonResult = remoteUserService.nameMap(userIds);
        int code = jsonResult.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonResult.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            throw new BusinessException("获取用户异常:" + msg);
        }
        Map<String, String> userName = jsonResult.getObject(Consts.JSON_RESULT_DATA, Map.class);
        appList.forEach(app -> {
            app.setProjectName(projName.getOrDefault(app.getProjectId(), CharSequenceUtil.EMPTY));
            app.setFlowName(flowName.getOrDefault(app.getFlowId(), CharSequenceUtil.EMPTY));
            app.setCreatorName(userName.getOrDefault(String.valueOf(app.getCreator()), CharSequenceUtil.EMPTY));
        });

        List<ModelApp> pageList = appList.stream().skip((dto.getPageNum() - 1L) * dto.getPageSize()).limit(dto.getPageSize())
                .collect(Collectors.toList());
        long size = appList.size();
        return PageUtil.customPageInfo(dto.getPageNum(), dto.getPageSize(), pageList, size);
    }

    public Map<String, Object> operationStatistics(Long id) {
        QueryWrapper<BusinessSystemApp> wrapper = new QueryWrapper<>();
        BusinessSystemApp businessSystemApp = new BusinessSystemApp();
        businessSystemApp.setBusinessSystemId(id);
        wrapper.setEntity(businessSystemApp);
        List<BusinessSystemApp> list = businessSystemAppService.list(wrapper);
        // 获取该业务系统关联的所有应用
        List<ModelApp> appList = new ArrayList<>();
        list.forEach(item -> {
            ModelApp byId = modelAppService.getById(item.getAppId());
            if (byId != null) {
                appList.add(byId);
            }
        });
        Map<String, Object> result = new HashMap<>();
        // 应用类型 1批处理 2流处理 3同步处理
        Map<String, Object> batch = new HashMap<>();
        Map<String, Object> stream = new HashMap<>();
        Map<String, Object> synchronous = new HashMap<>();
//        // 运行状态 1: 未运行 2: 运行中 3: 运行成功 4: 运行失败
//        int batch1 = 0;
//        int batch2 = 0;
//        int batch3 = 0;
//        int batch4 = 0;
        // 运行状态 1: 已启用 2: 已禁用
        int batch1 = 0;
        int batch2 = 0;
        // 1：未运行 2：运行中 3：运行失败
        int stream1 = 0;
        int stream2 = 0;
        int stream3 = 0;
        // 1：禁用enable=0 2：启用enable=1
        int synchronous1 = 0;
        int synchronous2 = 0;
        for (ModelApp app : appList) {
            Integer type = app.getType();
            Integer status = app.getStatus();
            Integer enabled = app.getEnabled();
            switch (type) {
                case 1:
                    switch (enabled) {
                        case 0:
                            batch1++;
                            break;
                        case 1:
                            batch2++;
                            break;
                        default:
                            break;
                    }
                    break;
                case 2:
                    switch (status) {
                        case 1:
                            stream1++;
                            break;
                        case 2:
                            stream2++;
                            break;
                        case 4:
                            stream3++;
                            break;
                        default:
                            break;
                    }
                    break;
                case 3:
                    switch (enabled) {
                        case 0:
                            synchronous1++;
                            break;
                        case 1:
                            synchronous2++;
                            break;
                        default:
                            break;
                    }
                    break;
                default:
                    break;
            }
        }
//        batch.put("noRun", batch1);
//        batch.put("run", batch2);
//        batch.put("success", batch3);
//        batch.put("fail", batch4);
        batch.put("disable", batch1);
        batch.put("enable", batch2);
        stream.put("noRun", stream1);
        stream.put("run", stream2);
        stream.put("fail", stream3);
        synchronous.put("disable", synchronous1);
        synchronous.put("enable", synchronous2);
        result.put("batch", batch);
        result.put("stream", stream);
        result.put("synchronous", synchronous);
        return result;
    }

    public List<String> getAppIds(Long id) {
        QueryWrapper<BusinessSystemApp> queryWrapper = new QueryWrapper<>();
        BusinessSystemApp businessSystemApp = new BusinessSystemApp();
        businessSystemApp.setBusinessSystemId(id);
        queryWrapper.setEntity(businessSystemApp);
        List<BusinessSystemApp> list = businessSystemAppService.list(queryWrapper);
        List<String> result = new ArrayList<>();
        list.forEach(item -> {
            result.add(item.getAppId().toString());
        });
        return result;
    }

    public Boolean isAdmin() {
        JSONObject jsonObject = remoteUserService.getUserById(LoginHelper.getUserId());
        JSONObject data = jsonObject.getJSONObject("data");
        if(data != null && !data.isEmpty()){
            String isTenantAdmin = data.getString("isTenantAdmin");
            if ("1".equals(isTenantAdmin)) {
                return true;
            } else if ("0".equals(isTenantAdmin)) {
                return false;
            }
        }
        return false;
    }

    public void add(BusinessSystem businessSystem) {
        // 判断当前租户下是否重名
        Long tenantId = LoginHelper.getTenantId();
        List<BusinessSystem> list = lambdaQuery().eq(BusinessSystem::getName, businessSystem.getName())
                .eq(BusinessSystem::getTenantId, tenantId)
                .list();
        if (list != null && list.size() > 0) {
            throw new BusinessException("名称不能重复");
        }
        save(businessSystem);
    }

    public void modify(BusinessSystem businessSystem) {
        if (StringUtil.isNotBlank(businessSystem.getName())) {
            // 判断当前租户下是否重名
            Long tenantId = LoginHelper.getTenantId();
            List<BusinessSystem> list = lambdaQuery().eq(BusinessSystem::getName, businessSystem.getName())
                    .eq(BusinessSystem::getTenantId, tenantId)
                    .ne(BusinessSystem::getId, businessSystem.getId())
                    .list();
            if (list != null && list.size() > 0) {
                throw new BusinessException("名称不能重复");
            }
        }
        updateById(businessSystem);
    }

    public List<ModelApp> appList() {
        Long tenantId = LoginHelper.getTenantId();
        QueryWrapper<ModelApp> wrapper = new QueryWrapper<>();
        ModelApp entity = new ModelApp();
        entity.setTenantId(tenantId);
        wrapper.setEntity(entity);
        List<ModelApp> appList = modelAppService.list(wrapper);
        // 获取id
        Set<Long> projectIds = new HashSet<>();
        Set<Long> flowIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        appList.forEach(app -> {
            projectIds.add(app.getProjectId());
            flowIds.add(app.getFlowId());
            userIds.add(app.getCreator());
        });

        // 组装其他信息
        Map<Long, String> projName = modelProjectService.nameMap(projectIds);
        Map<Long, String> flowName = modelProcDefService.nameMap(flowIds);
        JSONObject jsonResult = remoteUserService.nameMap(userIds);
        int code = jsonResult.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonResult.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            throw new BusinessException("获取用户异常:" + msg);
        }
        Map<String, String> userName = jsonResult.getObject(Consts.JSON_RESULT_DATA, Map.class);
        appList.forEach(app -> {
            app.setProjectName(projName.getOrDefault(app.getProjectId(), CharSequenceUtil.EMPTY));
            app.setFlowName(flowName.getOrDefault(app.getFlowId(), CharSequenceUtil.EMPTY));
            app.setCreatorName(userName.getOrDefault(String.valueOf(app.getCreator()), CharSequenceUtil.EMPTY));
        });
        return appList;
    }

    public List<ModelApp> getAppList(Long id, ModelAppPageDto dto) {
        QueryWrapper<BusinessSystemApp> wrapper = new QueryWrapper<>();
        BusinessSystemApp businessSystemApp = new BusinessSystemApp();
        businessSystemApp.setBusinessSystemId(id);
        wrapper.setEntity(businessSystemApp);
        List<BusinessSystemApp> list = businessSystemAppService.list(wrapper);
        List<ModelApp> appList = new ArrayList<>();
        list.forEach(item -> {
            QueryWrapper<ModelApp> appQueryWrapper = new QueryWrapper<>();
            ModelApp entity = new ModelApp();
            entity.setId(item.getAppId());
            appQueryWrapper.eq("id", item.getAppId());
            if (StringUtil.isNotBlank(dto.getName()))
                appQueryWrapper.like("name", dto.getName());
            if (!ObjectUtil.isNull(dto.getType()))
                appQueryWrapper.eq("type", dto.getType());
            appList.addAll(modelAppService.list(appQueryWrapper));
        });

        // 获取id
        Set<Long> projectIds = new HashSet<>();
        Set<Long> flowIds = new HashSet<>();
        Set<Long> userIds = new HashSet<>();
        appList.forEach(app -> {
            projectIds.add(app.getProjectId());
            flowIds.add(app.getFlowId());
            userIds.add(app.getCreator());
        });

        // 组装其他信息
        Map<Long, String> projName = modelProjectService.nameMap(projectIds);
        Map<Long, String> flowName = modelProcDefService.nameMap(flowIds);
        JSONObject jsonResult = remoteUserService.nameMap(userIds);
        int code = jsonResult.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonResult.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            throw new BusinessException("获取用户异常:" + msg);
        }
        Map<String, String> userName = jsonResult.getObject(Consts.JSON_RESULT_DATA, Map.class);
        appList.forEach(app -> {
            app.setProjectName(projName.getOrDefault(app.getProjectId(), CharSequenceUtil.EMPTY));
            app.setFlowName(flowName.getOrDefault(app.getFlowId(), CharSequenceUtil.EMPTY));
            app.setCreatorName(userName.getOrDefault(String.valueOf(app.getCreator()), CharSequenceUtil.EMPTY));
        });

        return appList;
    }
}
