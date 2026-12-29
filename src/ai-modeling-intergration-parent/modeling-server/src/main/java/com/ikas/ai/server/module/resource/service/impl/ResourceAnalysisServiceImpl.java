package com.ikas.ai.server.module.resource.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.common.constant.CacheConstants;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.feign.RemoteTenantService;
import com.ikas.ai.common.model.TriangleTunple;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.handle.JsonResult;
import com.ikas.ai.server.module.dashboard.model.AppResource;
import com.ikas.ai.server.module.flow.enums.ModelRunModeEnum;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.model.model.vo.ModelTenantResourceVo;
import com.ikas.ai.server.module.model.service.ModelAppResourceService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.resource.dao.ResourceAnalysisDao;
import com.ikas.ai.server.module.resource.model.ResourceUseQuery;
import com.ikas.ai.server.module.resource.model.dto.ModelResourceDTO;
import com.ikas.ai.server.module.resource.model.vo.*;
import com.ikas.ai.server.module.resource.service.ResourceAnalysisService;
import com.ikas.ai.server.schedule.task.ModelAppMonitorAlarmServiceTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 租户资源监测统计分析
 * @author dbh
 */
@SuppressWarnings("all")
@Service
public class ResourceAnalysisServiceImpl implements ResourceAnalysisService {

    @Resource
    private ModelAppResourceService modelAppResourceService;
    @Resource
    private ModelProcDefService modelProcDefService;
    @Resource
    private RemoteTenantService remoteTenantService;
    @Resource
    private ResourceAnalysisDao resourceAnalysisDao;
    @Resource
    private ModelAppMonitorAlarmServiceTask modelAppMonitorAlarmServiceTask;
    @Autowired
    private ModelAppService modelAppService;

    /**
     * 统计cpu及内存柱状图数据，以及下钻数据
     * @param projectId
     * @param name
     * @return
     */
    @Override
    public CpuAndMemoryRespVO cpuAndMemoryAnalysis(Long projectId, String name) {
        CpuAndMemoryRespVO respVO = new CpuAndMemoryRespVO();
        Long tenantId = LoginHelper.getTenantId();
        JSONObject jsonObject = remoteTenantService.list(tenantId, "self");
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "获取租户资源接口异常, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONArray dataObject = jsonObject.getJSONArray(JsonResult.TAGDATA);
        List<SysTenantResourceConfigVO> resourceConfigVOS = dataObject.toJavaList(SysTenantResourceConfigVO.class);
        if(!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String sparkCpu = resourceConfigVO.getSparkCpu();
            String executeCpu = resourceConfigVO.getExecuteCpu();
            if(StringUtil.isNotBlank(sparkCpu) && StringUtil.isNotBlank(executeCpu)){
                String s1 = sparkCpu.split("-")[0];
                String s2 = sparkCpu.split("-")[1];
                String s3 = executeCpu.split("-")[0];
                String s4 = executeCpu.split("-")[1];
                respVO.setCpuNumMax(Integer.parseInt(s1) >= Integer.parseInt(s3) ? (Integer.parseInt(s1) + "核") : (Integer.parseInt(s3) + "核"));
                respVO.setMemoryMax(Integer.parseInt(s2) >= Integer.parseInt(s4) ? (Integer.parseInt(s2) + "G") : (Integer.parseInt(s4) + "G"));
            }
        }
        ResourceUseQuery resourceUseQuery = new ResourceUseQuery();
        resourceUseQuery.setTenantId(tenantId);
        if (projectId == null) {
            int cpuTotal = 0;
            long memoryTotal = 0;
            List<ChartVO> list = new ArrayList<>();
            List<ResourceUseRespVO> useRespVOS = resourceAnalysisDao.selectTenantResource(resourceUseQuery);
            Map<TriangleTunple<Long, String, String>, List<ResourceUseRespVO>> map = useRespVOS.stream().collect(Collectors.groupingBy(item -> (TriangleTunple.<Long, String, String>of(item.getProjectId(), item.getProjectName(), item.getServiceName()))));
            for (Map.Entry<TriangleTunple<Long, String, String>, List<ResourceUseRespVO>> entry: map.entrySet()) {
                TriangleTunple<Long, String, String> entryKey = entry.getKey();
                String project_id = entryKey.getData1().toString();
                String project_name = entryKey.getData2();
                String service_name = entryKey.getData3();
                ChartVO chartVO = new ChartVO();
                chartVO.setX(project_name);
                chartVO.setProjectId(Long.parseLong(project_id));
                List<ResourceUseRespVO> res = entry.getValue();
                List<ChartChildVO> childList = new ArrayList<>();
                ChartChildVO chartChildVO = new ChartChildVO();
                chartChildVO.setName(service_name);
                long cpuNum = 0;
                long memoryNum = 0;

                List<ModelAppResourceDTO> dtos = res.stream().map(item -> {
                    //实时查询数据
                    ModelAppResourceDTO dto = new ModelAppResourceDTO();
                    dto.setTenantId(tenantId);
                    dto.setAppId(item.getVersionId());
                    dto.setProjectId(item.getProjectId());
                    // 应用共享资源，flowInstance = 0;
                    Long instance;
                    if (item.getAppId() > 0) {
                        instance = 0l;
                    } else {
                        instance = item.getObjectId();
                    }
                    dto.setFlowInstanceId(instance);
                    return dto;
                }).collect(Collectors.toList());
                List<ModelAppResourceVo> modelAppResourceVos = modelAppResourceService.getAppResources(dtos);
                if (!CollectionUtil.isEmpty(modelAppResourceVos)) {
                    cpuNum = modelAppResourceVos.stream().mapToLong(i -> Long.parseLong(i.getCores())).sum();
                    memoryNum = modelAppResourceVos.stream().mapToLong(ModelAppResourceVo::getMemoryMB).sum();
                }
                chartChildVO.setCpuNum(cpuNum);
                double value = new BigDecimal(memoryNum / 1024.0f).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                chartChildVO.setMemoryNum(value);
                childList.add(chartChildVO);
                chartVO.setChildList(childList);
                list.add(chartVO);
            }
            respVO.setList(list);
            //计算汇总数据
            ModelTenantResourceVo modelTenantResourceVo = modelAppResourceService.getRealTimeTenantResource(tenantId);
            cpuTotal = modelTenantResourceVo.getCores().intValue();
            memoryTotal = modelTenantResourceVo.getMemoryMB().intValue();
            respVO.setCpuNum(cpuTotal + "核");
            double value = new BigDecimal(memoryTotal / 1024.0f).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            respVO.setMemory(value + "G");
        } else {
            int cpuTotal = 0;
            long memoryTotal = 0;
            //处理下钻数据
            List<ChartVO> childlist = new ArrayList<>();
            resourceUseQuery.setProjectId(projectId);
            List<ResourceUseRespVO> useRespVOS = resourceAnalysisDao.selectTenantResource(resourceUseQuery);
            List<ResourceUseRespVO> list = useRespVOS.stream().filter(item -> name.equals(item.getServiceName())).collect(Collectors.toList());
            for (ResourceUseRespVO item: list ) {
                ChartVO chartVO1 = new ChartVO();
                chartVO1.setX("-".equals(item.getName())?item.getFlowName():item.getName());
                List<ChartChildVO> childList = new ArrayList<>();
                ChartChildVO chartChildVO = new ChartChildVO();
                chartChildVO.setName(item.getServiceName());
                //实时查询数据
                ModelAppResourceDTO dto = new ModelAppResourceDTO();
                dto.setTenantId(tenantId);
                dto.setAppId(item.getVersionId());
                dto.setProjectId(projectId);
                dto.setFlowInstanceId(item.getVersionId() > 0 ? 0l:item.getObjectId());
                ModelAppResourceVo modelAppResourceVo = modelAppResourceService.getAppResource(dto);
                if (modelAppResourceVo != null) {
                    chartChildVO.setCpuNum(Long.parseLong(modelAppResourceVo.getCores()));
                    double value = new BigDecimal(modelAppResourceVo.getMemoryMB() / 1024.0f).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    chartChildVO.setMemoryNum(value);
                } else {
                    chartChildVO.setCpuNum(0L);
                    chartChildVO.setMemoryNum(0L);
                }
                childList.add(chartChildVO);
                chartVO1.setChildList(childList);
                childlist.add(chartVO1);
            }
            respVO.setList(childlist);
            JSONObject object = modelAppResourceService.getRealTimeResourceByProject(tenantId, projectId);
            AppResource appResource = object.toJavaObject(AppResource.class);
            if(appResource != null){
                cpuTotal = appResource.getCores();
                memoryTotal = appResource.getMemoryMB();
            }
            respVO.setCpuNum(cpuTotal + "核");
            double value = new BigDecimal(memoryTotal / 1024.0f).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
            respVO.setMemory(value + "G");
        }
        return respVO;
    }

    /**
     * 磁盘柱状图统计
     * @param projectId
     * @param name
     * @return
     */
    @Override
    public DiskRespVO diskAnalysis(Long projectId, String name) {
        DiskRespVO respVO = new DiskRespVO();
        Long tenantId = LoginHelper.getTenantId();
        JSONObject jsonObject = remoteTenantService.list(tenantId, "self");
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "获取租户资源接口异常, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONArray dataObject = jsonObject.getJSONArray(JsonResult.TAGDATA);
        List<SysTenantResourceConfigVO> resourceConfigVOS = dataObject.toJavaList(SysTenantResourceConfigVO.class);
        if(!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String diskSize = resourceConfigVO.getDiskSize();
            respVO.setStoreMax(diskSize);
        }
        Long diskTotal = 0L;
        ResourceUseQuery resourceUseQuery = new ResourceUseQuery();
        resourceUseQuery.setTenantId(tenantId);
        if(projectId == null){
            List<ChartVO> list = new ArrayList<>();
            List<ResourceUseRespVO> useRespVOS = (List<ResourceUseRespVO>) JedisUtil.getObject(CacheConstants.RESOURCE_USE_PREFIX + tenantId);
            if(CollectionUtil.isEmpty(useRespVOS)) {
                resourceUseQuery.setStatus(GlobalConstants.STATUS_2);
                useRespVOS = resourceAnalysisDao.usePageQuery(resourceUseQuery);
                JedisUtil.setObject(CacheConstants.RESOURCE_USE_PREFIX + tenantId, useRespVOS, 14);
            }
            diskTotal = modelAppResourceService.getTenantDiskConsumed(tenantId);

            Map<String, List<ResourceUseRespVO>> map = useRespVOS.stream().collect(Collectors.groupingBy(item -> (item.getProjectId() + "_" + item.getProjectName())));
            for (Map.Entry<String, List<ResourceUseRespVO>> entry: map.entrySet()) {
                String entryKey = entry.getKey();
                String proejctId = entryKey.split("_")[0];
                String projectName = entryKey.split("_")[1];
                ChartVO chartVO = new ChartVO();
                chartVO.setX(projectName);
                chartVO.setProjectId(Long.parseLong(proejctId));
                List<ChartChildVO> childList = new ArrayList<>();
                List<ResourceUseRespVO> res = entry.getValue();
                Map<String, List<ResourceUseRespVO>> listMap = res.stream().collect(Collectors.groupingBy(ResourceUseRespVO::getServiceName));
                for (Map.Entry<String, List<ResourceUseRespVO>> entry1 : listMap.entrySet()) {
                    ChartChildVO chartChildVO = new ChartChildVO();
                    chartChildVO.setName(entry1.getKey());
                    List<Long> appIds = entry1.getValue().stream().map(ResourceUseRespVO::getVersionId).collect(Collectors.toList());
                    Long diskNum = modelAppResourceService.getAppDiskConsumeds(tenantId, appIds);
                    chartChildVO.setNum(diskNum.doubleValue()/1024/1024/1024);
                    childList.add(chartChildVO);
                }
                chartVO.setChildList(childList);
                list.add(chartVO);
            }
            respVO.setList(list);
        } else {
            List<ChartVO> childlist = new ArrayList<>();
            resourceUseQuery.setProjectId(projectId);
            List<ResourceUseRespVO> useRespVOS = resourceAnalysisDao.usePageQuery(resourceUseQuery);
            List<ResourceUseRespVO> respVOS = useRespVOS.stream().filter(item -> name.equals(item.getServiceName())).collect(Collectors.toList());
            for (ResourceUseRespVO item: respVOS) {
                ChartVO chartVO1 = new ChartVO();
                chartVO1.setX(item.getName());
                List<ChartChildVO> childList = new ArrayList<>();
                Long appId = item.getVersionId();
                if(appId != null && appId.longValue() > 0){
                    ChartChildVO chartChildVO = new ChartChildVO();
                    chartChildVO.setName(item.getServiceName());
                    Long diskNum = modelAppResourceService.getAppDiskConsumed(tenantId, appId);
                    chartChildVO.setNum(diskNum.doubleValue()/1024/1024/1024);
                    childList.add(chartChildVO);
                    chartVO1.setChildList(childList);
                    childlist.add(chartVO1);
                    diskTotal += diskNum;
                } else {
                    ChartChildVO chartChildVO = new ChartChildVO();
                    chartChildVO.setName(item.getServiceName());
                    chartChildVO.setNum(0.00);
                    childList.add(chartChildVO);
                    chartVO1.setChildList(childList);
                    childlist.add(chartVO1);
                }
            }
            respVO.setList(childlist);
        }
        BigDecimal num = new BigDecimal(diskTotal.doubleValue()/1024/1024/1024);
        double dd = num.setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
        respVO.setStore(dd + "G");
        return respVO;
    }

    /**
     * qps 统计
     * @param projectId
     * @param name
     * @return
     */
    @Override
    public QPSRespVO qpsAnalysis(Long projectId, String name) {
        QPSRespVO respVO = new QPSRespVO();
        Long tenantId = LoginHelper.getTenantId();
        JSONObject jsonObject = remoteTenantService.list(tenantId, "self");
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "获取租户资源接口异常, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONArray dataObject = jsonObject.getJSONArray(JsonResult.TAGDATA);
        List<SysTenantResourceConfigVO> resourceConfigVOS = dataObject.toJavaList(SysTenantResourceConfigVO.class);
        if(!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String qps = resourceConfigVO.getQps();
            respVO.setQpsMax(qps);
        }
        int qpsTotal = 0;
        ResourceUseQuery resourceUseQuery = new ResourceUseQuery();
        resourceUseQuery.setTenantId(tenantId);
        if(projectId == null){
            List<ChartVO> list = new ArrayList<>();
            List<ResourceUseRespVO> useRespVOS = (List<ResourceUseRespVO>) JedisUtil.getObject(CacheConstants.RESOURCE_USE_PREFIX + tenantId);
            if(CollectionUtil.isEmpty(useRespVOS)) {
                resourceUseQuery.setStatus(GlobalConstants.STATUS_2);
                useRespVOS = resourceAnalysisDao.usePageQuery(resourceUseQuery);
                JedisUtil.setObject(CacheConstants.RESOURCE_USE_PREFIX + tenantId, useRespVOS, 14);
            }
            Double qpsDouble = modelAppResourceService.getQpsTenantId(tenantId);
            qpsTotal = qpsDouble.intValue();

            Map<String, List<ResourceUseRespVO>> map = useRespVOS.stream().collect(Collectors.groupingBy(item -> (item.getProjectId() + "_" + item.getProjectName())));
            for (Map.Entry<String, List<ResourceUseRespVO>> entry: map.entrySet()) {
                String entryKey = entry.getKey();
                String pid = entryKey.split("_")[0];
                String pname = entryKey.split("_")[1];
                ChartVO chartVO = new ChartVO();
                chartVO.setX(pname);
                chartVO.setProjectId(Long.parseLong(pid));
                List<ChartChildVO> childList = new ArrayList<>();
                Double qpsNum = 0d;
                List<ResourceUseRespVO> res = entry.getValue();
                ChartChildVO chartChildVO = new ChartChildVO();
                chartChildVO.setName("应用服务");
                List<Long> appIds = res.stream().filter(item -> "应用服务".equals(item.getServiceName())).map(ResourceUseRespVO::getVersionId).collect(Collectors.toList());
                if(!CollectionUtil.isEmpty(appIds)){
                    Map<Long, Double> qpsByAppIds = modelAppResourceService.getQpsByAppIds(appIds);
                    qpsNum = qpsByAppIds != null ? qpsByAppIds.entrySet().stream().mapToDouble(Map.Entry::getValue).sum() : 0;
                }
                chartChildVO.setNum(qpsNum);
                childList.add(chartChildVO);
                chartVO.setChildList(childList);
                list.add(chartVO);
            }
            respVO.setList(list);
        } else {
            List<ChartVO> childlist = new ArrayList<>();
            resourceUseQuery.setProjectId(projectId);
            List<ResourceUseRespVO> list = resourceAnalysisDao.usePageQuery(resourceUseQuery);
            List<ResourceUseRespVO> voList = list.stream().filter(item -> "应用服务".equals(item.getServiceName())).collect(Collectors.toList());
            for (ResourceUseRespVO item : voList) {
                ChartVO chartVO1 = new ChartVO();
                chartVO1.setX(item.getName());
                List<ChartChildVO> childList = new ArrayList<>();
                ChartChildVO chartChildVO = new ChartChildVO();
                chartChildVO.setName("应用服务");
                Long appId = item.getVersionId();
                if(appId != null && appId.longValue() > 0){
                    Double qps = modelAppResourceService.getQpsByAppId(appId);
                    chartChildVO.setNum(qps != null ? qps : 0);
                    childList.add(chartChildVO);
                    chartVO1.setChildList(childList);
                    childlist.add(chartVO1);
                    qpsTotal += qps;
                } else {
                    chartChildVO.setNum(0.00);
                    childList.add(chartChildVO);
                    chartVO1.setChildList(childList);
                    childlist.add(chartVO1);
                }
            }
            respVO.setList(childlist);
        }
        respVO.setQps(qpsTotal);
        return respVO;
    }

    /**
     * 资源使用列表
     * @param resourceUseQuery
     * @return
     */
    @Override
    public List<ResourceUseRespVO> usePageQuery(ResourceUseQuery resourceUseQuery) {
        List<ResourceUseRespVO> list = null;
        resourceUseQuery.setTenantId(LoginHelper.getTenantId());
        Boolean isPublish = resourceUseQuery.getIsPublish();
        if (isPublish == null) {
            list = resourceAnalysisDao.usePageQuery(resourceUseQuery);
        } else if(isPublish){
            list = resourceAnalysisDao.publishPageQuery(resourceUseQuery);
        } else {
            list = resourceAnalysisDao.unPublishPageQuery(resourceUseQuery);
        }
        if (!CollectionUtil.isEmpty(list)) {
            list.forEach(item -> {
                String publish = item.getIsPublish();
                if("未发布".equals(publish)){
                    //查训练流程所需资源
                    ModelProcDef modelProcDef = modelProcDefService.getById(item.getFlowId());
                    JSONObject config = modelProcDef.getFlowResource();
                    if(config != null && !config.isEmpty()) {
                        setResource(item, modelProcDef.getMode(), config);
                   } else {
                       getResourceRPC(item);
                   }
                } else if ("已发布".equals(publish)) {
                    ModelApp modelApp = modelAppService.getById(item.getAppId());
                    JSONObject config = StringUtil.isNotEmpty(modelApp.getConfigJson()) ? JSON.parseObject(modelApp.getConfigJson()) : null;
                    if(config != null && !config.isEmpty()) {
                        setResource(item, modelApp.getMode(), config);
                    } else {
                        getResourceRPC(item);
                    }
                } else{
                    getResourceRPC(item);
                }
            });
        }
        return list;
    }

    private void setResource(ResourceUseRespVO item, String mode, JSONObject config) {
        if (mode.equals(ModelRunModeEnum.CLUSTER.getMode())) {
            SysTenantResourceConfigVO resourceConfigVO = config.toJavaObject(SysTenantResourceConfigVO.class);
            item.setCpuMemory("-");
            String sparkCpu = resourceConfigVO.getSparkCpu();
            item.setCpuMemoryMax(StringUtil.isNotBlank(sparkCpu)? sparkCpu.split("-")[0] +"核CPU; " + sparkCpu.split("-")[1]+"GB内存" : "-");
            item.setDisk("-");
            item.setDiskMax(resourceConfigVO.getDiskSize() +"GB");
            item.setQps("-");
            item.setQpsMax(resourceConfigVO.getQps());
        } else {
            item.setCpuMemoryMax(config.getString("cores") + "核CPU;" + config.getString("memoryGB") + "GB内存");
            item.setDiskMax(config.getString("diskSize") + "GB");
            item.setQpsMax(config.getString("qs"));
            item.setQps("-");
            item.setCpuMemory("-");
            item.setDisk("-");
        }
    }


    @Override
    public List<ModelAppResourceVo> realTimeCpuAndMemory(List<ModelResourceDTO> modelResourceList) {
        if(CollectionUtil.isEmpty(modelResourceList)){
            return null;
        }
        // 未发布且流程实例为0，无法统计实时资源
        modelResourceList = modelResourceList.stream().filter(item -> {
            if (item.getAppId() == -1 && item.getObjectId() == 0) {
                return false;
            }
            return true;
        }).collect(Collectors.toList());
        List<ModelAppResourceDTO> list = modelResourceList.stream().map(item -> {
            Long tenantId = item.getTenantId();
            Long projectId = item.getProjectId();
            Long instanceId;
            if (item.getAppId() > 0) {
                instanceId = 0l;
            } else {
                instanceId = item.getObjectId();
            }
            ModelAppResourceDTO appResourceDTO = ModelAppResourceDTO.builder().tenantId(tenantId).appId(item.getAppId()).projectId(projectId).flowInstanceId(instanceId).build();
            return appResourceDTO;
        }).collect(Collectors.toList());
        List<ModelAppResourceVo> appResources = modelAppResourceService.getAppResources(list);
        if (!CollectionUtil.isEmpty(appResources)) {
            Map<String, ModelResourceDTO> listMap = modelResourceList.stream().collect(Collectors.toMap(item -> item.getTenantId() + "_" + item.getProjectId() + "_" + item.getAppId() + "_" + item.getObjectId(), Function.identity()));
            for (ModelAppResourceVo item :appResources) {
                String[] appNames = item.getAppName().split("_");
                Long tenantId = Long.valueOf(appNames[0]);
                Long projectId = Long.valueOf(appNames[1]);
                Long appId = Long.valueOf(appNames[2]);
                Long instanceId = Long.valueOf(appNames[3]);
                String key = tenantId + "_" + projectId + "_" + appId + "_" + instanceId;
                ModelResourceDTO dto = listMap.get(key);

                Long flowId = 0l;
                if(Objects.nonNull(dto)) {
                    flowId = dto.getFlowId();
                    long diskConsumed = modelAppResourceService.getaAppDiskConsumed(appId > 0 ? appId : flowId);
                    Double qps = modelAppResourceService.getQpsByAppId(appId);
                    item.setDiskMB(diskConsumed);
                    item.setQps(qps.intValue());
                } else {
                    item.setDiskMB(0L);
                    item.setQps(0);
                }
                item.setProjectId(projectId);
                item.setFlowId(flowId);
                item.setObjectId(instanceId);
                item.setAppId(appId);
                //实时获取数据匹配是否产生告警值
                modelAppMonitorAlarmServiceTask.modelInstanceAlarm();
                item.setLevel(null);
            }
        }
        return appResources;
    }

    /**
     * 通过远程调用获取租户资源
     * @return
     */
    private void getResourceRPC(ResourceUseRespVO item){
        //查询租户资源配置
        JSONObject jsonObject = remoteTenantService.list(LoginHelper.getTenantId(), "app");
        int code = jsonObject.getIntValue(JsonResult.TAGCODE);
        Assert.isTrue(code == 200, "获取租户资源接口异常, 异常信息: " + jsonObject.getString(JsonResult.TAGMSG));
        JSONArray dataObject = jsonObject.getJSONArray(JsonResult.TAGDATA);
        List<SysTenantResourceConfigVO> resourceConfigVOS = dataObject.toJavaList(SysTenantResourceConfigVO.class);
        if(!CollectionUtil.isEmpty(resourceConfigVOS)){
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().filter(obj -> obj.getType().equals("appMax")).findFirst().get();
            item.setCpuMemory("-");
            String sparkCpu = resourceConfigVO.getSparkCpu();
            item.setCpuMemoryMax(StringUtil.isNotBlank(sparkCpu)? sparkCpu.split("-")[0] +"核CPU; " + sparkCpu.split("-")[1]+"GB内存" : "-");
            item.setDisk("-");
            item.setDiskMax(resourceConfigVO.getDiskSize() +"GB");
            item.setQps("-");
            item.setQpsMax(resourceConfigVO.getQps());
        }
    }


}
