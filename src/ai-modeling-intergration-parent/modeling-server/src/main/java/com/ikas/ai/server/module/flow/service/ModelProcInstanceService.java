package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.Consts;
import com.ikas.ai.common.feign.RemoteResourceClient;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import com.ikas.ai.common.model.dto.TemplateProjectDto;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.flow.dao.ModelProcInstanceDao;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeExecDao;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.dto.SubFlowTemplateDTO;
import com.ikas.ai.server.module.flow.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 操作流程实例的service
 * @Author: qi.yilai
 * @Date: 2022/8/17 15:05
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcInstanceService extends ServiceImpl<ModelProcInstanceDao, ModelProcInstance> {

    @Autowired
    private ModelProcInstanceDao modelProcInstanceDao;

    @Autowired
    private ModelProcNodeExecDao modelProcNodeExecDao;

    @Autowired
    @Lazy
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcNodeExecService modelProcNodeExecService;

    @Autowired
    private FlowService flowService;

    @Autowired
    private ModelProcNodeHistoryService modelProcNodeHistoryService;

    @Autowired
    private ModelProcNodeService modelProcNodeService;

    @Autowired
    private ModelProcNodeTypeService modelProcNodeTypeService;

    @Autowired
    private RemoteResourceClient remoteResourceClient;

    @Autowired
    private ClickHouseService clickHouseService;

    public List<ModelProcInstance> selectByModelProcDefId(Long id) {
        LambdaQueryChainWrapper<ModelProcInstance> lambdaQueryChainWrap = new LambdaQueryChainWrapper<>(modelProcInstanceDao);
        return lambdaQueryChainWrap.eq(ModelProcInstance::getModelProcDefId, id)
                .list();
    }
    /**
     * 获取最新的流程实例
     *
     * @param modelProcDefId
     * @return
     */
    public ModelProcStatusDto getCurrentModelProcInstance(Long modelProcDefId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcDefId);
        LambdaQueryWrapper<ModelProcInstance> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(ModelProcInstance::getModelProcDefId, modelProcDefId);
        lambdaQueryWrapper.eq(ModelProcInstance::getId, modelProcDef.getCurrentProcInstanceId());
        ModelProcInstance modelProcInstance = baseMapper.selectOne(lambdaQueryWrapper);
        if (Objects.isNull(modelProcInstance)) {
            return null;
        }
        // 修正流程状态显示正执行，但是流程引擎已经重启的bug
        boolean error = false;
        if (modelProcInstance.isExecuting() && !flowService.isExecuting(modelProcDefId, modelProcInstance.getId())) {
            modelProcInstance.setStatus(FlowStatus.FAILURE.getStatus());
            modelProcInstanceDao.updateById(modelProcInstance);
            error = true;
        }

        ModelProcStatusDto modelProcStatusDto = new ModelProcStatusDto();
        List<ModelProcNodeExec> nodeExecs = modelProcNodeExecService.getModelProcNodeExec(modelProcInstance.getId());
        if (error) {
            nodeExecs.forEach(exec -> {
                if (exec.isExecuting()) {
                    exec.setStatus(AlgorithmNodeStatus.FAILURE.getStatus());
                    modelProcNodeExecDao.updateById(exec);
                }
            });
        }
        List<ModelProcNodeHistory> modelProcNodeHistoryList = modelProcNodeHistoryService.queryNodesByProcDefIdAndInstanceId(modelProcDefId, modelProcInstance.getId());
        modelProcStatusDto.setModelProcInstance(modelProcInstance);
        modelProcStatusDto.setNodeExecs(nodeExecs);
        modelProcNodeHistoryList.forEach(modelProcNodeHistory -> modelProcNodeHistory.setId(modelProcNodeHistory.getModelProcNodeId()));
        modelProcStatusDto.setNodes(modelProcNodeHistoryList);
        return modelProcStatusDto;
    }

    /**
     * 定时任务调用方法(删除流程实例及流程执行，删除clickhouse数据）
     */
    public void cleanupInstance() {
        while (true) {
            //要删除的实例集合
            List<ModelProcInstance> modelProcInstances = modelProcInstanceDao.selectHistory();
            if (modelProcInstances.isEmpty()) {
                break;
            }
            List<Long> instanceIds = modelProcInstances.stream().map(ModelProcInstance::getId).collect(Collectors.toList());
            //要删除的执行集合
            List<ModelProcNodeExec> modelProcNodeExecs = modelProcNodeExecDao.selectHistoryByModelProcInstanceIds(instanceIds);
            if (modelProcNodeExecs.isEmpty()) {
                break;
            }
            List<String> collections = new ArrayList<>();
            modelProcNodeExecs.forEach(exec -> collections.addAll(StringUtils.isNotBlank(exec.getResultCollections()) ? Arrays.asList(exec.getResultCollections().split(",")) : new ArrayList<>()));
            collections.forEach(collection -> {
                clickHouseService.dropTable(collection, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, collection);
                String countKey = String.format(DataSetConstants.CLICKHOUSE_MAX_ID_COLLECTION, collection);
                RedisUtil.del(columnsKey, countKey);
                log.info("删除分布式表{}成功", collection);
                int slot = collection.indexOf(DataSetConstants.DISTRIBUTE_TABLE_NAME_SUFFIX);
                if (slot > 0) {
                    String localTable = collection.substring(0, slot);
                    clickHouseService.dropTable(localTable, DataSetConstants.CLICK_HOUSE_CLUSTER_NAME);
                    log.info("删除分本地表{}成功", localTable);
                }
            });
            log.info("清理表成功，具体表如下：{}, 数量：{}", JSON.toJSONString(collections), collections.size());
            //执行删除操作
            log.info("执行删除操作开始,deleteInstanceIds:{},deleteExecIds:{}", instanceIds, modelProcNodeExecs.stream().map(ModelProcNodeExec::getId).collect(Collectors.toList()));
            modelProcInstanceDao.deleteBatchIds(instanceIds);
            modelProcNodeExecDao.deleteBatchIds(modelProcNodeExecs.stream().map(ModelProcNodeExec::getId).collect(Collectors.toList()));
            log.info("删除操作结束");
        }
    }

    /**
     * 定时任务调用方法(删除应用的流程实例及流程节点exec）
     */
    public void cleanupAppInstance() {
        try {
            //要删除的实例集合
            Long maxId = modelProcInstanceDao.getAppMaxModelProcInstanceId();
            if (Objects.isNull(maxId) && maxId <= 0) {
                return;
            }
            log.info("cleanupAppInstance id < {}的实例记录", maxId);
            while (true) {
                try {
                    // 分批次删除
                    int count = modelProcNodeExecService.deleteProcNodeExecSmallerThanFlowInstanceId(maxId);
                    if (count <=0) {
                        break;
                    }
                    log.info("删除1千条 t_model_proc_node_exec 记录成功");
                } catch (Exception e) {
                    log.error("cleanupAppInstance error", e);
                }
            }
            while (true) {
                try {
                    int count = modelProcInstanceDao.removeAppModelProcInstance(maxId);
                    if (count <=0) {
                        break;
                    }
                    log.info("删除1千条 t_model_proc_instance 记录成功");
                } catch (Exception e) {
                    log.error("cleanupAppInstance error", e);
                }
            }
        } catch (Exception exception) {
            log.error("cleanupAppInstance error", exception);
        }
    }

    /**
     * 保存流程模板(子流程)
     *
     * @param modelProcInstanceId
     * @param nodeId
     */
    public void saveModelProcTemplate(Long modelProcInstanceId, Long nodeId, SubFlowTemplateDTO subFlowTemplateDTO) {
        ModelProcInstance modelProcInstance = getById(modelProcInstanceId);
        ModelProcNodeExec modelProcNodeExec = modelProcNodeExecService.selectLastByNodeIdAndInstanceId(nodeId, modelProcInstanceId);
        if (Objects.isNull(modelProcNodeExec) && modelProcNodeExec.getStatus() != AlgorithmNodeStatus.SUCCESS.getStatus()) {
            throw new BusinessException("只有运行成功的子流程节点才能保存为流程模板");
        }

        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcInstance.getModelProcDefId());

        ModelProcNode currentNode = modelProcNodeService.getById(nodeId);
        List<ModelProcNode> subNodes = modelProcNodeService.querySubNodesByProcDefId(modelProcInstance.getModelProcDefId(), currentNode);
        List<Long> nodeTypeIds = subNodes.stream().map(ModelProcNode::getModelProcNodeTypeId).distinct().collect(Collectors.toList());
        List<ModelProcNodeType> nodeTypes = modelProcNodeTypeService.listByIds(nodeTypeIds);

        TemplateProjectDto templateProjectDtoDto = new TemplateProjectDto();
        templateProjectDtoDto.setNodeType(createTemplateNode(nodeTypes));
        templateProjectDtoDto.setName(subFlowTemplateDTO.getName());
        templateProjectDtoDto.setContent(subFlowTemplateDTO.getContent());
        templateProjectDtoDto.setDescription(subFlowTemplateDTO.getDescription());
        templateProjectDtoDto.setType(subFlowTemplateDTO.getType());
        templateProjectDtoDto.setInput(subFlowTemplateDTO.getInput());
        templateProjectDtoDto.setOutput(subFlowTemplateDTO.getOutput());
        templateProjectDtoDto.setModelProjectId(modelProcDef.getModelProjectId());

        JSONObject jsonResult = remoteResourceClient.receiveFromPlatformForTemplateProject(templateProjectDtoDto);
        int code = jsonResult.getIntValue(Consts.JSON_RESULT_CODE);
        String msg = jsonResult.getString(Consts.JSON_RESULT_MSG);
        if (code != HttpStatus.OK.value()) {
            throw new BusinessException("保存模板异常, 错误:" + msg);
        }
    }

    private List<TemplateNodeDto> createTemplateNode(List<ModelProcNodeType> nodeTypes) {
        return nodeTypes.stream().map(nodeType -> {
            TemplateNodeDto templateNodeDto = new TemplateNodeDto();
            templateNodeDto.setId(nodeType.getId().intValue());
            templateNodeDto.setTypeName(nodeType.getTypeName());
            templateNodeDto.setDescription(nodeType.getDescription());
            templateNodeDto.setFunctionDesc(nodeType.getFunctionDesc());
            return templateNodeDto;
        }).collect(Collectors.toList());
    }
}
