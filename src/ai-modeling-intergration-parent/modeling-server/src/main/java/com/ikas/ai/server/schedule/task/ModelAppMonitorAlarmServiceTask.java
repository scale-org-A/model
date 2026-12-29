package com.ikas.ai.server.schedule.task;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.google.common.collect.Lists;
import com.ikas.ai.common.utils.LocalDateTimeUtil;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.server.module.flow.dao.ModelProcDefDao;
import com.ikas.ai.server.module.flow.dao.ModelProcInstanceDao;
import com.ikas.ai.server.module.flow.dao.PublishModeProcDao;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.model.dao.ModelAppDao;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.ModelAppMonitorAlarmResourceDTO;
import com.ikas.ai.server.module.model.model.dto.ModelAppResourceDTO;
import com.ikas.ai.server.module.model.model.vo.ModelAppResourceVo;
import com.ikas.ai.server.module.model.service.ModelAppMonitorAlarmService;
import com.ikas.ai.server.module.model.service.ModelAppResourceService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.project.dao.ModelProjectDao;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
@Async("schedule")
@SuppressWarnings("all")
public class ModelAppMonitorAlarmServiceTask {

    @Autowired
    private ModelAppMonitorAlarmService modelAppMonitorAlarmService;
    @Autowired
    private ModelAppResourceService modelAppResourceService;
    @Autowired
    private ModelAppService modelAppService;
    @Autowired
    private ModelProcInstanceDao modelProcInstanceDao;
    @Autowired
    private ModelProcDefDao modelProcDefDao;
    @Autowired
    private PublishModeProcDao publishModeProcDao;
    @Autowired
    private ModelAppDao modelAppDao;
    @Autowired
    private ModelProjectDao modelProjectDao;

    @Scheduled(cron = "${schedule.modelInstanceAlarm}")
    public void modelInstanceAlarm() {
        log.info("========== start the modelInstanceAlarm task ==========");
        //获取所有正在运行的应用实例，查询该实例对应的资源告警规则，判断是几级告警
        LambdaQueryChainWrapper<ModelProcInstance> insWrapper = new LambdaQueryChainWrapper<>(modelProcInstanceDao);
        //所有正在执行的流程实例
        List<ModelProcInstance> executingInstanceList = insWrapper.eq(ModelProcInstance::getStatus, FlowStatus.STARTING.getStatus()).list();
        if (CollectionUtils.isEmpty(executingInstanceList)) {
            return;
        }
        log.info("executingInstanceList size:{}", executingInstanceList.size());
        //已发布的实例
        List<ModelProcInstance> appInstanceList = executingInstanceList.stream().filter(i -> i.getType() == 2).collect(Collectors.toList());
        //未发布的实例
        List<ModelProcInstance> flowInstanceList = executingInstanceList.stream().filter(i -> i.getType() == 1).collect(Collectors.toList());

        List<ModelAppMonitorAlarmResourceDTO> modelAppMonitorAlarmResourceDTOList = new ArrayList<>();
        //未发布的建模流程
        if (CollectionUtils.isNotEmpty(flowInstanceList)) {
            log.info("model-flow list size:{}", flowInstanceList.size());
            //实例id-实例实体 map
            Map<Long, ModelProcInstance> instanceMap = executingInstanceList.stream().collect(Collectors.toMap(ModelProcInstance::getId, f -> f));
            //流程表id集合
            List<Long> projectDefIds = executingInstanceList.stream().map(ModelProcInstance::getModelProcDefId).collect(Collectors.toList());
            LambdaQueryChainWrapper<ModelProcDef> defWrapper = new LambdaQueryChainWrapper<>(modelProcDefDao);
            //根据流程实例id查询对应工程id集合
            List<ModelProcDef> modelProcDefList = defWrapper.in(ModelProcDef::getId, projectDefIds).list();
            //对应工程集合
            Set<Long> proIds = modelProcDefList.stream().map(ModelProcDef::getModelProjectId).collect(Collectors.toSet());
            LambdaQueryChainWrapper<ModelProject> projectLambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(modelProjectDao);
            List<ModelProject> projectList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(proIds)) {
                projectList = projectLambdaQueryChainWrapper.in(ModelProject::getId, proIds).list();
            }
            Map<Long, ModelProject> projectMap = projectList.stream().collect(Collectors.toMap(ModelProject::getId, Function.identity()));
            //defId和对应工程id map
            Map<Long, Long> defProjectMap = modelProcDefList.stream().collect(Collectors.toMap(ModelProcDef::getId, ModelProcDef::getModelProjectId));
            //流程id-》流程实体map
            Map<Long, ModelProcDef> procDefMap = modelProcDefList.stream().collect(Collectors.toMap(ModelProcDef::getId, Function.identity()));

            List<ModelAppResourceDTO> modelAppResourceDTOS = flowInstanceList.stream().map(modelProcInstance -> {
                //每个实例对应的cpu等消耗
                Long tenantId = modelProcInstance.getTenantId();
                Long modelProcDefId = modelProcInstance.getModelProcDefId();
                Long instanceId = modelProcInstance.getId();
                Long projectId = defProjectMap.get(modelProcDefId);
                // 未发布 appId = -1
                return ModelAppResourceDTO.builder().tenantId(tenantId).flowInstanceId(instanceId).appId(-1l).projectId(projectId).build();
            }).collect(Collectors.toList());
            //cpu 内存
            log.info("get cpu-mem requestParams:{}", JSON.toJSONString(modelAppResourceDTOS));
            List<ModelAppResourceVo> appResourceVoList = modelAppResourceService.getAppResources(modelAppResourceDTOS);
            log.info("get cpu-mem list:{}", JSON.toJSONString(appResourceVoList));
            //构建cpu 内存告警集合
            appResourceVoList.forEach(modelAppResourceVo -> {
                String[] appNames = modelAppResourceVo.getAppName().split("_");
                Long tenantId = Long.valueOf(appNames[0]);
                Long projectId = Long.valueOf(appNames[1]);
                Long appId = Long.valueOf(appNames[2]);
                Long instanceId = Long.valueOf(appNames[3]);
                Long flowId = instanceMap.get(instanceId).getModelProcDefId();
                ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO = new ModelAppMonitorAlarmResourceDTO();
                modelAppMonitorAlarmResourceDTO.setAlarmTime(new Date());
                modelAppMonitorAlarmResourceDTO.setAlarmName(tenantId + "-" + instanceId + "-" + "cpu-内存告警-" + LocalDateTimeUtil.getCurDateTime());
                modelAppMonitorAlarmResourceDTO.setPublishStatus(1);
                modelAppMonitorAlarmResourceDTO.setCpuCoreNum(Integer.valueOf(modelAppResourceVo.getCores()));
                modelAppMonitorAlarmResourceDTO.setMemory((double) (modelAppResourceVo.getMemoryMB() / 1024));
                ModelProject modelProject = projectMap.get(projectId);
                modelAppMonitorAlarmResourceDTO.setProjectName(modelProject == null ? null : modelProject.getName());
                modelAppMonitorAlarmResourceDTO.setProjectId(projectId);
                modelAppMonitorAlarmResourceDTO.setFlowId(flowId);
                ModelProcDef modelProcDef = procDefMap.get(flowId);
                modelAppMonitorAlarmResourceDTO.setFlowName(modelProcDef.getName());
                modelAppMonitorAlarmResourceDTO.setTenantId(tenantId);
                modelAppMonitorAlarmResourceDTOList.add(modelAppMonitorAlarmResourceDTO);
            });

            //磁盘:未发布的用流程id，发布之后用应用的id
            //未发布的集合
            flowInstanceList.forEach(modelProcInstance -> {
                log.info("get disk size request,tenantId:{},appId:{}", modelProcInstance.getTenantId(), modelProcInstance.getId());
                long appDiskConsumed = modelAppResourceService.getAppDiskConsumed(modelProcInstance.getTenantId(), modelProcInstance.getModelProcDefId());
                log.info("get disk result disk-size:{}", appDiskConsumed);
                ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO = new ModelAppMonitorAlarmResourceDTO();
                modelAppMonitorAlarmResourceDTO.setAlarmTime(new Date());
                modelAppMonitorAlarmResourceDTO.setAlarmName(modelProcInstance.getModelProcDefId() + "-" + "磁盘告警-" + LocalDateTimeUtil.getCurDateTime());
                modelAppMonitorAlarmResourceDTO.setPublishStatus(1);
                modelAppMonitorAlarmResourceDTO.setDiskSize(appDiskConsumed);
                //根据流程id获取工程id
                ModelProject modelProject = projectMap.get(defProjectMap.get(modelProcInstance.getModelProcDefId()));
                modelAppMonitorAlarmResourceDTO.setProjectName(modelProject == null ? null : modelProject.getName());
                modelAppMonitorAlarmResourceDTO.setProjectId(defProjectMap.get(modelProcInstance.getModelProcDefId()));
                ModelProcDef modelProcDef = procDefMap.get(modelProcInstance.getModelProcDefId());
                modelAppMonitorAlarmResourceDTO.setFlowName(modelProcDef.getName());
                modelAppMonitorAlarmResourceDTO.setFlowId(modelProcInstance.getModelProcDefId());
                modelAppMonitorAlarmResourceDTO.setTenantId(modelProcInstance.getTenantId());
                modelAppMonitorAlarmResourceDTOList.add(modelAppMonitorAlarmResourceDTO);
            });
        }
        //已发布的构建报警
        if (CollectionUtils.isNotEmpty(appInstanceList)) {
            log.info("publish-app list size:{}", appInstanceList.size());
            //实例id-实例实体 map
            Map<Long, ModelProcInstance> instanceMap = executingInstanceList.stream().collect(Collectors.toMap(ModelProcInstance::getId, f -> f));
            //流程表id集合
            List<Long> projectDefIds = executingInstanceList.stream().map(ModelProcInstance::getModelProcDefId).collect(Collectors.toList());
            LambdaQueryChainWrapper<ModelProcDef> defWrapper = new LambdaQueryChainWrapper<>(modelProcDefDao);
            //根据流程实例id查询对应工程id集合
            List<ModelProcDef> modelProcDefList = defWrapper.in(ModelProcDef::getId, projectDefIds).list();
            //对应工程集合
            Set<Long> proIds = modelProcDefList.stream().map(ModelProcDef::getModelProjectId).collect(Collectors.toSet());
            LambdaQueryChainWrapper<ModelProject> projectLambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(modelProjectDao);
            List<ModelProject> projectList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(proIds)) {
                projectList = projectLambdaQueryChainWrapper.in(ModelProject::getId, proIds).list();
            }
            Map<Long, ModelProject> projectMap = projectList.stream().collect(Collectors.toMap(ModelProject::getId, Function.identity()));
            //流程id-》流程实体map
            Map<Long, ModelProcDef> procDefMap = modelProcDefList.stream().collect(Collectors.toMap(ModelProcDef::getId, Function.identity()));
            //查找app
            Set<Long> instanceIds = executingInstanceList.stream().map(ModelProcInstance::getId).collect(Collectors.toSet());
            LambdaQueryChainWrapper<PublishModelProc> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(publishModeProcDao);
            //实例对应publishProc集合
            List<PublishModelProc> publishModelProcList = lambdaQueryChainWrapper.in(PublishModelProc::getCurrentProcInstanceId, instanceIds).list();
            log.info("model-instance publishModelProcList:{}", CollectionUtils.isEmpty(publishModelProcList) ? new ArrayList<>() : JSON.toJSONString(publishModelProcList.stream().map(PublishModelProc::getName).collect(Collectors.toList())));
            if (CollectionUtils.isNotEmpty(publishModelProcList)) {
                List<Long> publishIds = publishModelProcList.stream().map(PublishModelProc::getId).collect(Collectors.toList());
                LambdaQueryChainWrapper<ModelApp> appLambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(modelAppDao);
                //当前publish对应的app集合
                List<ModelApp> appList = appLambdaQueryChainWrapper.in(ModelApp::getVersionId, publishIds).list();
                Map<Long, ModelApp> appMap = appList.stream().collect(Collectors.toMap(ModelApp::getVersionId, Function.identity()));
                //currentInstanceId不为空的map
                Map<Long, PublishModelProc> modelProcMap = publishModelProcList.stream().filter(i -> i.getCurrentProcInstanceId() != 0).collect(Collectors.toMap(PublishModelProc::getCurrentProcInstanceId, Function.identity()));

                List<ModelAppResourceDTO> modelAppResourceDTOS = publishModelProcList.stream().map(proc -> {
                    //每个实例对应的cpu等消耗
                    Long tenantId = proc.getTenantId();
                    Long projectId = proc.getProjectId();
                    Long appId = proc.getId();
                    return ModelAppResourceDTO.builder().tenantId(tenantId).flowInstanceId(0l).appId(appId).projectId(projectId).build();
                }).collect(Collectors.toList());
                //cpu 内存
                log.info("get cpu-mem requestParams:{}", JSON.toJSONString(modelAppResourceDTOS));
                List<ModelAppResourceVo> appResourceVoList = modelAppResourceService.getAppResources(modelAppResourceDTOS);
                log.info("get cpu-mem list:{}", JSON.toJSONString(appResourceVoList));
                //构建cpu 内存告警集合
                appResourceVoList.forEach(modelAppResourceVo -> {
                    String[] appNames = modelAppResourceVo.getAppName().split("_");
                    Long tenantId = Long.valueOf(appNames[0]);
                    Long projectId = Long.valueOf(appNames[1]);
                    Long appId = Long.valueOf(appNames[2]);
                    Long instanceId = Long.valueOf(appNames[3]);
                    ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO = new ModelAppMonitorAlarmResourceDTO();
                    modelAppMonitorAlarmResourceDTO.setAlarmTime(new Date());
                    modelAppMonitorAlarmResourceDTO.setAlarmName(tenantId + "-" + appId + "-" + "cpu-内存告警-" + LocalDateTimeUtil.getCurDateTime());
                    modelAppMonitorAlarmResourceDTO.setPublishStatus(2);
                    // 应用versionId对应t_publish_model_proc主键，在发布应用时创建，后者中current_proc_instance_id为当前流程实例id
                    //当前instance对应的publishProc
                    PublishModelProc publishModelProc = modelProcMap.get(instanceId);
                    //当前instance对应的modelApp
                    if (Objects.isNull(publishModelProc)) {
                        return;
                    }
                    Long flowId = publishModelProc.getModelProcDefId();
                    ModelApp modelApp = appMap.get(publishModelProc.getId());
                    modelAppMonitorAlarmResourceDTO.setAppType(modelApp == null ? 1 : modelApp.getType());
                    modelAppMonitorAlarmResourceDTO.setCpuCoreNum(Integer.valueOf(modelAppResourceVo.getCores()));
                    modelAppMonitorAlarmResourceDTO.setMemory((double) (modelAppResourceVo.getMemoryMB() / 1024));
                    ModelProject modelProject = projectMap.get(projectId);
                    modelAppMonitorAlarmResourceDTO.setProjectName(modelProject == null ? null : modelProject.getName());
                    modelAppMonitorAlarmResourceDTO.setProjectId(projectId);
                    modelAppMonitorAlarmResourceDTO.setFlowId(flowId);
                    ModelProcDef modelProcDef = procDefMap.get(flowId);
                    modelAppMonitorAlarmResourceDTO.setFlowName(modelProcDef.getName());
                    modelAppMonitorAlarmResourceDTO.setTenantId(tenantId);
                    modelAppMonitorAlarmResourceDTOList.add(modelAppMonitorAlarmResourceDTO);
                });
                //磁盘:未发布的用流程id，发布之后用应用的id
                //已发布的应用集合
                appInstanceList.forEach(modelProcInstance -> {
                    PublishModelProc publishModelProc = modelProcMap.get(modelProcInstance.getId());
                    if (Objects.isNull(publishModelProc)) {
                        return;
                    }
                    ModelApp modelApp = appMap.get(publishModelProc.getId());
                    if (Objects.isNull(modelApp)) {
                        return;
                    }
                    log.info("get disk size request,tenantId:{},appId:{}", modelProcInstance.getTenantId(), modelApp.getId());
                    long appDiskConsumed = modelAppResourceService.getAppDiskConsumed(modelProcInstance.getTenantId(), modelApp.getId());
                    log.info("get disk result disk-size:{}", appDiskConsumed);
                    ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO = new ModelAppMonitorAlarmResourceDTO();
                    modelAppMonitorAlarmResourceDTO.setAlarmTime(new Date());
                    modelAppMonitorAlarmResourceDTO.setAlarmName(modelApp.getId() + "-" + "磁盘告警-" + LocalDateTimeUtil.getCurDateTime());
                    modelAppMonitorAlarmResourceDTO.setPublishStatus(2);
                    modelAppMonitorAlarmResourceDTO.setAppType(modelApp.getType());
                    modelAppMonitorAlarmResourceDTO.setDiskSize(appDiskConsumed);
                    ModelProject modelProject = projectMap.get(modelApp.getProjectId());
                    modelAppMonitorAlarmResourceDTO.setProjectName(modelProject == null ? null : modelProject.getName());
                    modelAppMonitorAlarmResourceDTO.setProjectId(modelApp.getProjectId());
                    ModelProcDef modelProcDef = procDefMap.get(modelApp.getFlowId());
                    modelAppMonitorAlarmResourceDTO.setFlowName(modelProcDef.getName());
                    modelAppMonitorAlarmResourceDTO.setFlowId(modelApp.getFlowId());
                    modelAppMonitorAlarmResourceDTO.setTenantId(modelApp.getTenantId());
                    modelAppMonitorAlarmResourceDTOList.add(modelAppMonitorAlarmResourceDTO);
                });
                //qps 未发布的没有qps，发布之后用应用的id
                //已发布的应用实例集合
                Set<Long> appIds = new HashSet<>();
                //appIds
                if (CollectionUtils.isNotEmpty(appInstanceList)) {
                    appInstanceList.forEach(modelProcInstance -> {
                        //当前instance对应的publishProc
                        PublishModelProc publishModelProc = modelProcMap.get(modelProcInstance.getId());
                        //当前instance对应的modelApp
                        if (Objects.isNull(publishModelProc)) {
                            return;
                        }
                        ModelApp modelApp = appMap.get(publishModelProc.getId());
                        if (Objects.isNull(modelApp)) {
                            return;
                        }
                        appIds.add(modelApp.getId());
                    });
                }
                List<Long> ids = Lists.newArrayList(appIds);
                //appId,qps集合
                log.info("get qps requestParams:{}", JSON.toJSONString(ids));
                Map<Long, Double> qpsByAppIds = modelAppResourceService.getQpsByAppIds(ids);
                log.info("get qps result:{}", JSON.toJSONString(qpsByAppIds));
                List<ModelApp> modelApps = modelAppService.listByIds(appIds);
                //appid-app map
                Map<Long, ModelApp> appIdMap = modelApps.stream().collect(Collectors.toMap(ModelApp::getId, Function.identity()));
                if (qpsByAppIds != null) {
                    qpsByAppIds.forEach((appId, qps) -> {
                        ModelAppMonitorAlarmResourceDTO modelAppMonitorAlarmResourceDTO = new ModelAppMonitorAlarmResourceDTO();
                        modelAppMonitorAlarmResourceDTO.setAlarmTime(new Date());
                        modelAppMonitorAlarmResourceDTO.setAlarmName(appId + "-" + "qps告警-" + LocalDateTimeUtil.getCurDateTime());
                        modelAppMonitorAlarmResourceDTO.setPublishStatus(2);
                        // 应用versionId对应t_publish_model_proc主键，在发布应用时创建，后者中current_proc_instance_id为当前流程实例id
                        ModelApp modelApp = appIdMap.get(appId);
                        if (Objects.nonNull(modelApp)) {
                            ModelProject modelProject = projectMap.get(modelApp.getProjectId());
                            modelAppMonitorAlarmResourceDTO.setProjectName(modelProject == null ? null : modelProject.getName());
                            modelAppMonitorAlarmResourceDTO.setProjectId(modelApp.getProjectId());
                            modelAppMonitorAlarmResourceDTO.setFlowId(modelApp.getFlowId());
                            ModelProcDef modelProcDef = procDefMap.get(modelApp.getFlowId());
                            modelAppMonitorAlarmResourceDTO.setFlowName(modelProcDef.getName());
                            modelAppMonitorAlarmResourceDTO.setTenantId(modelApp.getTenantId());
                            modelAppMonitorAlarmResourceDTO.setAppType(modelApp.getType());
                        }
                        modelAppMonitorAlarmResourceDTO.setQps(qps.intValue());
                        modelAppMonitorAlarmResourceDTOList.add(modelAppMonitorAlarmResourceDTO);
                    });
                }
            }
        }
        modelAppMonitorAlarmService.judge(modelAppMonitorAlarmResourceDTOList);
        log.info("========== end the modelInstanceAlarm task ==========");
    }
}
