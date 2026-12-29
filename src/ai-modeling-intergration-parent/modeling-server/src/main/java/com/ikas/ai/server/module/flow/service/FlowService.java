package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteFlowClient;
import com.ikas.ai.common.feign.RemoteFlowStatisticsClient;
import com.ikas.ai.common.feign.RemoteTenantService;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.dto.PublishProcDTO;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.model.*;
import com.ikas.ai.server.module.model.model.vo.ModelTenantResourceVo;
import com.ikas.ai.server.module.model.service.ModelAppResourceService;
import com.ikas.ai.server.module.model.service.SysTenantResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Description: 流程相关的服务类
 * @Author: qi.yilai
 * @Date: 2022/8/22 10:49
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class FlowService {

    @Autowired
    @Lazy
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Autowired
    private ModelProcNodeExecService modelProcNodeExecService;

    @Autowired
    private ModelProcNodeHistoryService modelProcNodeHistoryService;

    @Autowired
    private RemoteFlowClient remoteFlowClient;

    @Resource
    private RemoteFlowStatisticsClient remoteFlowStatisticsClient;

    @Autowired
    private RemoteTenantService remoteTenantService;

    @Autowired
    private ModelAppResourceService modelAppResourceService;
    @Resource
    private SysTenantResourceService sysTenantResourceService;

    /**
     * 启动流程
     *
     * @param flowId
     * @param user
     * @return
     */
    public ModelProcStatusDto startFlow(long flowId, SysUser user) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%s", flowId));
        }
//        if(!resourceCheck(modelProcDef, user, modelProcDef.getMode())){
//            throw new BusinessException("租户资源已用完，无法启动");
//        }

        JSONObject result = remoteFlowClient.startFlow(flowId, user.getId());
        return getStatusForStarFlow(flowId, result);
    }

    /**
     * 指定节点id 启动流程
     *
     * @param flowId
     * @param nodeId
     * @param user
     * @return
     */
    public ModelProcStatusDto startFlow(long flowId, String nodeId, SysUser user) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%s", flowId));
        }
//        if(!resourceCheck(modelProcDef, user, modelProcDef.getMode())){
//            throw new BusinessException("租户资源已用完，无法启动");
//        }

        JSONObject result = remoteFlowClient.startFlow(flowId, nodeId, user.getId());
        return getStatusForStarFlow(flowId, result);
    }

    /**
     * 启动从缓存节点执行流程
     *
     * @param flowId
     * @param user
     * @return
     */
    public ModelProcStatusDto startFromCachedFlow(long flowId, SysUser user) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%s", flowId));
        }
//        if(!resourceCheck(modelProcDef, user, modelProcDef.getMode())){
//            throw new BusinessException("租户资源已用完，无法启动");
//        }

        JSONObject result = remoteFlowClient.startFromCachedFlow(flowId, user.getId());
        return getStatusForStarFlow(flowId, result);
    }

    /**
     * 检测是否满足tenant资源限制
     * 如果未查询到mode，则默认以local模式启动，只检查spark driver的相关参数
     * 资源计算规则（+1 applicationMaster占用1个执行器）：
     *  cpu总数 =（执行器+1） * executorCPU数 + DriverCPU数
     *  内存总数=（执行器+1）* （executor内存+堆外内存） + Driver内存
     *  堆外内存默认1G
     * @param modelProcDef
     * @param user
     * @param mode 启动模式：light、local、cluster
     * @return
     */
    private boolean resourceCheck(ModelProcDef modelProcDef, SysUser user,String mode) {
        // light模式无需检测
        if ("light".equals(mode)) {
            return true;
        } else {
            //0.获取并处理已经使用的tenant资源量
            ModelTenantResourceVo realTimeTenantResource = modelAppResourceService.getRealTimeTenantResource(user.getTenantId());
            if (Objects.isNull(realTimeTenantResource)) {
                realTimeTenantResource = new ModelTenantResourceVo(user.getTenantId());
            }

            //1.现获取流程需要的资源量，包括cpu和内存,以及执行器数量
            JSONObject needResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
            // needResource 可能为空
            if (needResource.isEmpty()) {
                throw new BusinessException("无法获取流程已使用资源，流程id：" + modelProcDef.getId());
            }
            int[] sparkCpuNeedRes = getSparkCpuNeedRes(needResource, mode);
            int[] executorCpuNeedRes = getExecuteCpuNeedRes(needResource, mode);
            int acutorNeedRes = getAcutorNeedRes(needResource, mode);

            //2.获取租户的最大资源量限制，包括cpu和内存
            List<SysTenantResourceConfigVO> tenantMaxResource = sysTenantResourceService.listConfig(user.getTenantId(), "self");
            // tenantMaxResource 可能为空
            if (tenantMaxResource.isEmpty()) {
                throw new BusinessException("无法获取租户的最大资源限制，租户id：" + user.getTenantId());
            }
            int[] sparkCpuMaxResInTenant = getSparkCpuMaxResInTenant(tenantMaxResource);
            int[] executeCpuMaxResInTenant = getExecuteCpuMaxResInTenant(tenantMaxResource);

            //3.检测资源限制
            if ("cluster".equals(mode)) {
                //cluster模式需检测spark driver和executor相关参数限制
                //对于executor相关参数需 乘以 acutorNeedRes
                //记录应用需求的资源信息
                log.info("app 需要的DRIVER CPU:{}核和内存:{} MB,EXECUTOR CPU:{}核和内存:{} MB",
                        sparkCpuNeedRes[0],
                        sparkCpuNeedRes[1] * 1024,
                        executorCpuNeedRes[0] * (acutorNeedRes + 1),
                        (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1));

                // 记录租户实际使用的资源信息
                log.info("租户已经使用的DRIVER CPU:{}核和内存:{} MB,EXECUTOR CPU:{}核和内存:{} MB",
                        (Objects.isNull(realTimeTenantResource) ? 0 : realTimeTenantResource.getLocal().getCores()),
                        (Objects.isNull(realTimeTenantResource) ? 0 : realTimeTenantResource.getLocal().getMemoryMB()),
                        (Objects.isNull(realTimeTenantResource) ? 0 : realTimeTenantResource.getCluster().getCores()),
                        (Objects.isNull(realTimeTenantResource) ? 0 : realTimeTenantResource.getCluster().getMemoryMB()));


                // 记录租户的限制资源情况
                log.info("租户的限制资源情况，DRIVER CPU为：{}核，内存：{} MB,EXECUTOR CPU为：{}核，内存：{} MB",
                        sparkCpuMaxResInTenant[0],
                        sparkCpuMaxResInTenant[1] * 1024,
                        executeCpuMaxResInTenant[0],
                        executeCpuMaxResInTenant[1] * 1024);


                if (realTimeTenantResource.getCluster().getCores() + executorCpuNeedRes[0] * (acutorNeedRes + 1) <= executeCpuMaxResInTenant[0] && realTimeTenantResource.getCluster().getMemoryMB() + (executorCpuNeedRes[1] + 1) * 1024 * (acutorNeedRes + 1) <= executeCpuMaxResInTenant[1] * 1024
                        && realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0] <= sparkCpuMaxResInTenant[0] && realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024 <= sparkCpuMaxResInTenant[1] * 1024) {
                    return true;
                }else {
                    return false;
                }
            } else {
                //local模式只需检测spark driver相关参数限制
                // 记录应用配置信息
                log.info("app需要的CPU:{}核，内存:{} MB", sparkCpuNeedRes[0], sparkCpuNeedRes[1] * 1024);

                // 记录租户当前使用的资源信息
                log.info("租户已经使用的DRIVER CPU：{}核 和内存:{} MB", realTimeTenantResource.getLocal().getCores(), realTimeTenantResource.getLocal().getMemoryMB());

                // 记录租户的资源限制情况
                log.info("租户的限制资源情况，DRIVER CPU为：{}核，内存：{} MB",
                        sparkCpuMaxResInTenant[0],
                        sparkCpuMaxResInTenant[1] * 1024);

                if (realTimeTenantResource.getLocal().getCores() + sparkCpuNeedRes[0] <= sparkCpuMaxResInTenant[0] && realTimeTenantResource.getLocal().getMemoryMB() + sparkCpuNeedRes[1] * 1024 <= sparkCpuMaxResInTenant[1] * 1024) {
                    return true;
                } else {
                    return false;
                }
            }
        }

    }

    private int[] getSparkCpuNeedRes(JSONObject needResource,String mode){
        int[] sparkCpuNeedRes = null;
        //获取流程需要的资源量，包括cpu和内存
        if ("cluster".equals(mode)) {
            String sparkCpuNeed = needResource.getString("sparkCpu");
            if (StringUtil.isNotBlank(sparkCpuNeed)) {
                sparkCpuNeedRes = Arrays.stream(sparkCpuNeed.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        } else {
            int cores = needResource.getIntValue("cores");
            int memoryGB = needResource.getIntValue("memoryGB");
            sparkCpuNeedRes = new int[]{cores, memoryGB};
        }

        return sparkCpuNeedRes;
    }

    private int[] getExecuteCpuNeedRes(JSONObject needResource,String mode){
        int[] executeCpuNeedRes = null;
        //获取流程需要的资源量，包括cpu和内存
        if ("cluster".equals(mode)) {
            String executeCpuNeed = needResource.getString("executeCpu");
            if (StringUtil.isNotBlank(executeCpuNeed)) {
                executeCpuNeedRes = Arrays.stream(executeCpuNeed.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        } else {
            return null;
        }

        return executeCpuNeedRes;
    }

    private int getAcutorNeedRes(JSONObject needResource,String mode){
        //获取流程需要的执行器数量
        if ("cluster".equals(mode)) {
            return needResource.getIntValue("actuator");
        } else {
            return 0;
        }
    }

    private int[] getSparkCpuMaxResInTenant(List<SysTenantResourceConfigVO> resourceConfigVOS){
        int[] sparkCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String sparkCpuMax = resourceConfigVO.getSparkCpu();
            if(StringUtil.isNotBlank(sparkCpuMax)){
                sparkCpuMaxRes = Arrays.stream(sparkCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return sparkCpuMaxRes;
    }

    private int[] getExecuteCpuMaxResInTenant(List<SysTenantResourceConfigVO> resourceConfigVOS){
        int[] executeCpuMaxRes = null;
        if (!CollectionUtil.isEmpty(resourceConfigVOS)) {
            SysTenantResourceConfigVO resourceConfigVO = resourceConfigVOS.stream().findFirst().get();
            String executeCpuMax = resourceConfigVO.getExecuteCpu();
            if(StringUtil.isNotBlank(executeCpuMax)){
                executeCpuMaxRes = Arrays.stream(executeCpuMax.split("-"))
                        .mapToInt(Integer::parseInt)
                        .toArray();
            }
        }
        return executeCpuMaxRes;
    }

    /**
     * 启动发布流程
     *
     * @param publishModelProc
     * @return
     */
    public long startPublishFlow(PublishModelProc publishModelProc,
                                 String config,
                                 String mode,
                                 Map<String, Object> flowParams, Map<Long, List<NodeConfig>> replaceNodeConfigs, String calcType) {
        log.info("start publish flow procId = {}", publishModelProc.getId());
        PublishProcDTO publishProcDTO = new PublishProcDTO();
        publishProcDTO.setFlowParams(Objects.isNull(flowParams) ? Maps.newHashMap() : flowParams);
        publishProcDTO.setReplaceNodeConfigs(replaceNodeConfigs);
        publishProcDTO.setUserId(publishModelProc.getUserId());
        publishProcDTO.setMode(mode);
        publishProcDTO.setJsonConfig(config);
        publishProcDTO.setCalcType(calcType);

        JSONObject result = remoteFlowClient.startPublishFlow(publishModelProc.getModelProcDefId(), publishModelProc.getId(), publishProcDTO);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("start publish flow failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("启动发布流程失败，调用流程服务异常"));
        }
        return result.getLongValue(Consts.JSON_RESULT_DATA);
    }

    private ModelProcStatusDto getStatusForStarFlow(long flowId, JSONObject result) {
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);

        if (code != HttpStatus.OK.value()) {
            log.error("start flow failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("启动流程失败，调用流程服务异常"));
        }
        long modelProcInstanceId = result.getLongValue(Consts.JSON_RESULT_DATA);
        ModelProcInstance modelProcInstance = modelProcInstanceService.getById(modelProcInstanceId);

        ModelProcStatusDto modelProcStatusDto = new ModelProcStatusDto();
        List<ModelProcNodeExec> nodeExecs = modelProcNodeExecService.getModelProcNodeExec(modelProcInstance.getId());
        modelProcStatusDto.setModelProcInstance(modelProcInstance);
        modelProcStatusDto.setNodeExecs(nodeExecs);
        //重新查找节点历史表
        List<ModelProcNodeHistory> modelProcNodeHistoryList = modelProcNodeHistoryService.queryNodesByProcDefIdAndInstanceId(flowId, modelProcInstance.getId());
        modelProcNodeHistoryList.forEach(modelProcNodeHistory -> modelProcNodeHistory.setId(modelProcNodeHistory.getModelProcNodeId()));
        modelProcStatusDto.setNodes(modelProcNodeHistoryList);
        return modelProcStatusDto;
    }

    /**
     * 暂停流程
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    public boolean stopFlow(Long modelProcDefId, long modelProcInstanceId) {
        JSONObject result = remoteFlowClient.stopFlow(modelProcDefId, modelProcInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }

    /**
     * 优雅停止流程
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    public boolean stopPublishFlow(Long modelProcDefId, Long modelProcInstanceId) {
        JSONObject result = remoteFlowClient.stopPublishFlow(modelProcDefId, modelProcInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }


    /**
     * 停止流程某个节点
     * @param flowId
     * @param nodeInstanceId
     * @return
     */
    public boolean stopFlowForNode(long flowId, String nodeInstanceId) {
        JSONObject result = remoteFlowClient.stopFlowForNodeId(flowId, nodeInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow forNode failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程节点失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }

    /**
     * 停止流程至节点
     * @param flowId
     * @param nodeInstanceId
     * @return
     */
    public JSONObject stopFlowToNode(long flowId, String nodeInstanceId) {
        JSONObject result = remoteFlowClient.stopFlowToNodeId(flowId, nodeInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow forNode failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程节点失败，调用流程服务异常"));
        }
        return result.getJSONObject(Consts.JSON_RESULT_DATA);
    }

    /**
     * 从某节点停止
     * @param flowId
     * @param nodeInstanceId
     * @return
     */
    public JSONObject stopFromNodeId(long flowId, String nodeInstanceId) {
        JSONObject result = remoteFlowClient.stopFlowFromNodeId(flowId, nodeInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow forNode failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程节点失败，调用流程服务异常"));
        }
        return result.getJSONObject(Consts.JSON_RESULT_DATA);
    }

    /**
     * 批量停止节点
     *
     * @param flowId
     * @param instanceIds
     * @return
     */
    public JSONObject stopFlowForNodes(long flowId, List<String> instanceIds) {
        JSONObject result = remoteFlowClient.stopFlowForNodes(flowId, instanceIds);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("stop flow forNode failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("停止流程节点失败，调用流程服务异常"));
        }
        return result.getJSONObject(Consts.JSON_RESULT_DATA);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    public boolean isExecuting(long modelProcDefId, long modelProcInstanceId) {
        JSONObject result = remoteFlowClient.isExecuting(modelProcDefId, modelProcInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("get flow execute status failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("获取流程状态失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     * @return
     */
    public boolean isPublishExecuting(long modelProcDefId, long modelProcInstanceId) {
        JSONObject result = remoteFlowClient.isPublishExecuting(modelProcDefId, modelProcInstanceId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("get flow execute status failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("获取流程状态失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @return
     */
    public boolean isExecutingForProcDef(long modelProcDefId) {
        JSONObject result = remoteFlowClient.isExecutingForProcDef(modelProcDefId);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            log.error("get flow execute status failure:{}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("获取流程状态失败，调用流程服务异常"));
        }
        return result.getBoolean(Consts.JSON_RESULT_DATA);
    }

    /**
     * 获取流程相关状态
     *
     * @return
     */
    public ModelProcStatusDto getModelProcInstanceStatus(long modelProcInstanceId) {
        ModelProcStatusDto modelProcStatusDto = new ModelProcStatusDto();
        ModelProcInstance modelProcInstance = modelProcInstanceService.getById(modelProcInstanceId);
        List<ModelProcNodeExec> nodeExecs = modelProcNodeExecService.getModelProcNodeExec(modelProcInstanceId);

        modelProcStatusDto.setModelProcInstance(modelProcInstance);
        modelProcStatusDto.setNodeExecs(nodeExecs);
        return modelProcStatusDto;
    }

    /**
     * 获取建模的流程快照
     *
     * @param flowInstance
     * @return
     */
    public JSONObject getNormalFlowSnapshot(Long flowInstance) {
        JSONObject result = remoteFlowStatisticsClient.getNormalFlowSnapshot(flowInstance);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);

        if (code != HttpStatus.OK.value()) {
            log.error("getNormalFlowSnapshot failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("获取建模的流程快照异常"));
        }
        return result.getJSONObject(Consts.JSON_RESULT_DATA);
    }

    /**
     * 获取应用的流程快照
     *
     * @param flowInstance
     * @return
     */
    public JSONObject getPublishFlowSnapshot(@PathVariable("flowInstance") Long flowInstance) {
        JSONObject result = remoteFlowStatisticsClient.getPublishFlowSnapshot(flowInstance);
        int code = result.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = result.getString(Consts.JSON_RESULT_MSG);

        if (code != HttpStatus.OK.value()) {
            log.error("getPublishFlowSnapshot failure: {}", msg);
            throw new BusinessException(Optional.ofNullable(msg).orElse("获取应用的流程快照异常"));
        }
        return result.getJSONObject(Consts.JSON_RESULT_DATA);
    }
}
