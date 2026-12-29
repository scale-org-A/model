package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.common.enums.NodeTypeEnum;
import com.ikas.ai.server.module.flow.dao.PublishModeProcDao;
import com.ikas.ai.server.module.flow.dto.ModelProcPublishDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 流程发布Service
 * @Author: qi.yilai
 * @Date: 2022/11/1 15:13
 * @Version: 1.0.0
 **/
@Service
public class PublishModelProcService extends ServiceImpl<PublishModeProcDao, PublishModelProc> {

    @Autowired
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcNodeService modelProcNodeService;

    @Autowired
    private NodeConfigService nodeConfigService;

    @Autowired
    private ModelProcNodeLineService modelProcNodeLineService;

    @Autowired
    private ModelProcInstanceService modelProcInstanceService;

    @Autowired
    private ModelProcParamsService modelProcParamsService;

    @Autowired
    private ModelTableReferenceService modelTableReferenceService;

    private static final String KAFKA_POLL_TYPE = "kafka_poll_type";
    private static final String KAFKA_POLL_TYPE_2 = "2";
    private static final String TABLE_NAME = "table_name";

    /**
     * 保存 发布流程相关数据
     *
     * @param modelProcPublishDTO
     */
    public PublishModelProc savePublishModelProc(ModelProcPublishDTO modelProcPublishDTO) {
        PublishModelProc publishModelProc = new PublishModelProc();
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcPublishDTO.getProcDefId());

        publishModelProc.setProjectId(modelProcPublishDTO.getProjectId());
        publishModelProc.setModelProcDefId(modelProcPublishDTO.getProcDefId());

        publishModelProc.setName(modelProcPublishDTO.getProcDefName());
        publishModelProc.setType(modelProcPublishDTO.getType().getType().byteValue());

        // 流程发布之后，关闭所有的缓存，避免产生的collection过多
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(modelProcPublishDTO.getProcDefId());
        nodes.stream().forEach(node -> {
            node.setCache((byte) -1);
        });
        publishModelProc.setNodes(JSON.toJSONString(nodes));

        if (!CollectionUtils.isEmpty(nodes)) {
            List<Long> nodeIds = nodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
            List<NodeConfig> configs = nodeConfigService.listByNodeIds(nodeIds);
            handleNodeConfig(configs, nodes);
            handleSyncFlowNodeConfig(modelProcPublishDTO, publishModelProc, nodes, configs);
            publishModelProc.setConfigs(JSON.toJSONString(configs));
        }

        ModelProcStatusDto modelProcStatusDto = modelProcInstanceService.getCurrentModelProcInstance(modelProcDef.getId());
        publishModelProc.setExecInfo(JSON.toJSONString(modelProcStatusDto));

        List<ModelProcNodeLine> lines = modelProcNodeLineService.getLinesByProcDefId(modelProcPublishDTO.getProcDefId());
        publishModelProc.setLines(JSON.toJSONString(lines));
        publishModelProc.setContent(modelProcDef.getContent());
        publishModelProc.setUserId(modelProcPublishDTO.getUser().getId());
        publishModelProc.setUserName(modelProcPublishDTO.getUser().getUserName());
        publishModelProc.setTenantId(modelProcPublishDTO.getUser().getTenantId());
        publishModelProc.setCreateTime(modelProcPublishDTO.getCreateTime());
        publishModelProc.setDataSourceIds(modelProcDef.getDataSourceIds());
        publishModelProc.setDataViewIds(modelProcDef.getDataViewIds());

        save(publishModelProc);
        modelTableReferenceService.saveTableReferenceByPublish(publishModelProc);
        return publishModelProc;
    }

    private void handleSyncFlowNodeConfig(ModelProcPublishDTO modelProcPublishDTO, PublishModelProc publishModelProc, List<ModelProcNode> nodes, List<NodeConfig> configs) {
        List<ModelProcParams> paramsList = modelProcParamsService.getProcDefParams(modelProcPublishDTO.getProcDefId());
        publishModelProc.setFlowParam(JSON.toJSONString(paramsList));
        if (modelProcPublishDTO.getType() == PublishAppType.SYNC) {
            ModelProcNode syncInput = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().orElse(null);
            ModelProcNode syncOutPut = nodes.stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().get();
            List<NodeConfig> syncInputList = Objects.isNull(syncInput) ? Lists.newArrayList() : configs.stream().filter(p -> p.getModelProcNodeId().equals( syncInput.getId())).collect(Collectors.toList());
            List<NodeConfig> syncOutPutList = configs.stream().filter(p -> p.getModelProcNodeId() .equals( syncOutPut.getId())).collect(Collectors.toList());
            publishModelProc.setSyncInput(JSON.toJSONString(syncInputList));
            publishModelProc.setSyncOutput(JSON.toJSONString(syncOutPutList));
        } else if (modelProcPublishDTO.getType() == PublishAppType.BATCH) {
            ModelProcNode syncInput = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().orElse(null);
            List<NodeConfig> syncInputList = Objects.isNull(syncInput) ? Lists.newArrayList() : configs.stream().filter(p -> p.getModelProcNodeId().equals( syncInput.getId())).collect(Collectors.toList());
            publishModelProc.setSyncInput(JSON.toJSONString(syncInputList));
        }
    }

    /**
     * 发布之后，将kafka_input 的拉取方式 kafka_poll_type 从 1 -> 2
     *
     * @param configs
     * @param nodes
     */
    private void handleNodeConfig(List<NodeConfig> configs, List<ModelProcNode> nodes) {
        long kafkaNodeId = 0;
        for (ModelProcNode node : nodes) {
            if (node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_INPUT.getId()) {
                kafkaNodeId = node.getId();
            }
        }
        if (kafkaNodeId > 0) {
            for (NodeConfig nodeConfig : configs) {
                if (nodeConfig.getParamName().equals(KAFKA_POLL_TYPE)) {
                    nodeConfig.setParamValue(KAFKA_POLL_TYPE_2);
                }
            }
        }
    }

    /**
     * 获取内容
     *
     * @param ids id集合
     * @return 结果集
     */
    public Map<Long, PublishModelProc> queryPublishModelProc(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().in(PublishModelProc::getId, ids).list().stream()
                .collect(Collectors.toMap(PublishModelProc::getId, Function.identity()));
    }
}
