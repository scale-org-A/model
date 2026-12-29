package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.common.enums.NodeTypeEnum;
import com.ikas.ai.server.module.flow.dao.ModelProcDefVersionDao;
import com.ikas.ai.server.module.flow.dto.ModelProcDefVersionDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcDefVersionSimplyDTO;
import com.ikas.ai.server.module.flow.dto.ModelProcStatusDto;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: ModelProcDefVersionService
 * @description: 操作流程版本Serivice
 * @author: qi.yilai
 * @create: 2024-12-09 17:33
 */
@Slf4j
@Service
public class ModelProcDefVersionService extends ServiceImpl<ModelProcDefVersionDao, ModelProcDefVersion> {

    @Resource
    private ModelProcDefService modelProcDefService;

    @Resource
    private ModelProcNodeService modelProcNodeService;

    @Resource
    private NodeConfigService nodeConfigService;

    @Resource
    private ModelProcInstanceService modelProcInstanceService;

    @Resource
    private ModelProcNodeLineService modelProcNodeLineService;

    @Resource
    private ModelProcParamsService modelProcParamsService;

    private static final String KAFKA_POLL_TYPE = "kafka_poll_type";
    private static final String KAFKA_POLL_TYPE_2 = "2";

    /**
     * 保存流程版本
     * @param modelProcDefVersionDTO
     * @return
     */
    public ModelProcDefVersion saveModelProcDefVersion(@RequestBody ModelProcDefVersionDTO modelProcDefVersionDTO) {
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcDefVersionDTO.getModelProcDefId());
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException("流程不存在");
        }
        if (Objects.isNull(modelProcDef.getCurrentProcInstanceId()) || modelProcDef.getCurrentProcInstanceId() <= 0) {
            throw new BusinessException("流程不满足发布条件，无法保存流程版本");
        }
        ModelProcInstance modelProcInstance = modelProcInstanceService.getById(modelProcDef.getCurrentProcInstanceId());
        if (Objects.isNull(modelProcInstance) || !Objects.equals(modelProcInstance.getStatus(), FlowStatus.SUCCESS.getStatus())) {
            throw new BusinessException("流程不满足发布条件，无法保存流程版本");
        }
        if (modelProcDef.getChange()) {
            throw new BusinessException("流程不满足发布条件，无法保存流程版本");
        }
        ModelProcDefVersion existVersion = getModelProcDefVersionByVersionId(modelProcDefVersionDTO.getModelProcDefId(), modelProcDefVersionDTO.getVersion());
        if (Objects.nonNull(existVersion)) {
            throw new BusinessException(String.format("保存失败，版本【V%d】已经存在", modelProcDefVersionDTO.getVersion()));
        }

        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(modelProcDefVersionDTO.getModelProcDefId());
        Long flowCount = nodes.stream().filter(node -> NodeType.KAFKA_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();
        Long syncInCount = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();
        Long syncOutCount = nodes.stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();

        PublishAppType type;
        //注意：如果同一个流程中同时包含多个满足条件节点处理
        if (syncInCount > 0 && syncOutCount ==1 ) {
            type = PublishAppType.SYNC;
        } else if (flowCount > 0) {
            type = PublishAppType.FLOW;
        } else {
            type = PublishAppType.BATCH;
        }

        List<ModelProcDefVersion> historyVersionList = getDefVersionList(modelProcDefVersionDTO.getModelProcDefId());
        if (!CollectionUtils.isEmpty(historyVersionList)) {
            historyVersionList.stream().forEach(version -> {
                if (!Objects.equals(version.getType(), type.getType())) {
                    throw new BusinessException("保存新的版本必须和历史版本的应用类型一致（必须都为【批处理】 或 【流处理】 或 【同步处理】）");
                }
            });
        }

        // 保存流程版本
        ModelProcDefVersion modelProcDefVersion = BeanUtils.convert(modelProcDefVersionDTO, ModelProcDefVersion.class);
        modelProcDefVersion.setContent(modelProcDef.getContent());
        modelProcDefVersion.setInferType(modelProcDef.getInferType());
        modelProcDefVersion.setDataSourceIds(modelProcDef.getDataSourceIds());
        modelProcDefVersion.setDataViewIds(modelProcDef.getDataViewIds());
        modelProcDefVersion.setType(type.getType());
        modelProcDefVersion.setCreateTime(new Date());
        modelProcDefVersion.setUpdateTime(new Date());
        modelProcDefVersion.setCreator(LoginHelper.getUsername());
        modelProcDefVersion.setTenantId(LoginHelper.getTenantId());

        nodes.stream().forEach(node -> {
            node.setCache((byte) -1);
        });
        modelProcDefVersion.setNodes(JSON.toJSONString(nodes));
        if (!CollectionUtils.isEmpty(nodes)) {
            List<Long> nodeIds = nodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
            List<NodeConfig> configs = nodeConfigService.listByNodeIds(nodeIds);
            handleNodeConfig(configs, nodes);
            handleSyncFlowNodeConfig(modelProcDefVersion, type, nodes, configs);
            modelProcDefVersion.setConfigs(JSON.toJSONString(configs));
        }
        ModelProcStatusDto modelProcStatusDto = modelProcInstanceService.getCurrentModelProcInstance(modelProcDef.getId());
        modelProcDefVersion.setExecInfo(JSON.toJSONString(modelProcStatusDto));
        List<ModelProcNodeLine> lines = modelProcNodeLineService.getLinesByProcDefId(modelProcDef.getId());
        modelProcDefVersion.setLines(JSON.toJSONString(lines));
        modelProcDefVersion.setResultColumnInfo(getResultColumnType(modelProcDefVersion));
        modelProcDefVersion.setKafkaOutputNodeConfig(getKafkaOutNodeConfig(modelProcDefVersion));

        save(modelProcDefVersion);
        return modelProcDefVersion;
    }

    public String resetStatus(String content) {
        JSONObject root = JSON.parseObject(content);
        return updateContent(root);
    }

    private String updateContent(JSONObject root) {
        JSONArray jsonArray = root.getJSONArray("nodes");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject node = jsonArray.getJSONObject(i);
            String nodeType = node.getJSONObject("data").getString("nodeTypeName");
            if (!nodeType.equals("sub_flow")) {
                node.getJSONObject("data").put("status", AlgorithmNodeStatus.RESET.getStatus());
            } else  {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                if (configs.isEmpty()) {
                    continue;
                }
                JSONObject config = configs.getJSONObject(0);
                String subContent = config.getString("paramValue");
                if (StringUtils.isNotEmpty(subContent)) {
                    JSONObject subRoot = JSON.parseObject(subContent);
                    config.put("paramValue", updateContent(subRoot));
                }
            }
        }
        return root.toJSONString();
    }

    /**
     * 将kafka_input 的拉取方式 kafka_poll_type 从 1 -> 2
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

    private void handleSyncFlowNodeConfig(ModelProcDefVersion modelProcDefVersion, PublishAppType type, List<ModelProcNode> nodes, List<NodeConfig> configs) {
        List<ModelProcParams> paramsList = modelProcParamsService.getProcDefParams(modelProcDefVersion.getModelProcDefId());
        modelProcDefVersion.setFlowParam(JSON.toJSONString(paramsList));
        if (type == PublishAppType.SYNC) {
            ModelProcNode syncInput = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().orElse(null);
            ModelProcNode syncOutPut = nodes.stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().get();
            List<NodeConfig> syncInputList = Objects.isNull(syncInput) ? Lists.newArrayList() : configs.stream().filter(p -> p.getModelProcNodeId().equals( syncInput.getId())).collect(Collectors.toList());
            List<NodeConfig> syncOutPutList = configs.stream().filter(p -> p.getModelProcNodeId() .equals( syncOutPut.getId())).collect(Collectors.toList());
            modelProcDefVersion.setSyncInput(JSON.toJSONString(syncInputList));
            modelProcDefVersion.setSyncOutput(JSON.toJSONString(syncOutPutList));
        } else if (type == PublishAppType.BATCH) {
            ModelProcNode syncInput = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().orElse(null);
            List<NodeConfig> syncInputList = Objects.isNull(syncInput) ? Lists.newArrayList() : configs.stream().filter(p -> p.getModelProcNodeId().equals( syncInput.getId())).collect(Collectors.toList());
            modelProcDefVersion.setSyncInput(JSON.toJSONString(syncInputList));
        }
    }

    /**
     * @param modelProcDefVersion 流程版本
     * @return 流程结果的字段类型
     * 对于批处理，返回null
     * 对于同步处理和流处理，返回最后一个节点的前驱节点结果的字段类型
     */
    private String getResultColumnType(ModelProcDefVersion modelProcDefVersion) {
        String columnType = null;

        if (modelProcDefVersion.getType().intValue() == PublishAppType.BATCH.getType()) {
            return null;
        } else if (modelProcDefVersion.getType().intValue() == PublishAppType.SYNC.getType()) {
            ModelProcNode syncOutNode = JSON.parseArray(modelProcDefVersion.getNodes(), ModelProcNode.class).stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).findFirst().get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(modelProcDefVersion.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(syncOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(modelProcDefVersion.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            List<String> columnTypes = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(columnTypes)) {
                columnType = columnTypes.get(0);
            }
        } else {
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(modelProcDefVersion.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if (!optionKafkaOutNode.isPresent()) {
                log.info("没有kafka输出组件，无法获取结果的字段类型信息");
                return null;
            }

            ModelProcNode kafkaOutNode = optionKafkaOutNode.get();
            List<ModelProcNodeLine> modelProcNodeLines = JSON.parseArray(modelProcDefVersion.getLines(), ModelProcNodeLine.class);
            Long preNodeId = modelProcNodeLines.stream().filter(line -> line.getToNode().equals(kafkaOutNode.getId())).map(ModelProcNodeLine::getFromNode).findFirst().get();

            List<ModelProcNodeExec> nodeExecs = JSON.parseObject(modelProcDefVersion.getExecInfo(), ModelProcStatusDto.class).getNodeExecs();
            List<String> columnTypes = nodeExecs.stream().filter(exec -> exec.getModelProcNodeId().equals(preNodeId)).map(ModelProcNodeExec::getColumnType).filter(Objects::nonNull).collect(Collectors.toList());
            if (!CollectionUtil.isEmpty(columnTypes)) {
                columnType = columnTypes.get(0);
            }
        }
        return columnType;
    }

    /**
     * @param modelProcDefVersion 流程版本
     * @return 流处理应用的kafka输出节点的配置对象列表
     * 对于批处理和同步处理应用，返回null
     * 对于流处理应用，返回其kafka输出节点的配置对象列表
     */
    private String getKafkaOutNodeConfig(ModelProcDefVersion modelProcDefVersion) {
        String kafkaOutNodeConfigs = null;

        if (modelProcDefVersion.getType().intValue() == PublishAppType.BATCH.getType() || modelProcDefVersion.getType().intValue() == PublishAppType.SYNC.getType()) {
            return null;
        } else {
            Optional<ModelProcNode> optionKafkaOutNode = JSON.parseArray(modelProcDefVersion.getNodes(), ModelProcNode.class).stream().filter(node -> node.getModelProcNodeTypeId() == NodeTypeEnum.KAFKA_OUTPUT.getId()).findFirst();
            if (!optionKafkaOutNode.isPresent()) {
                log.info("没有kafka输出组件，无法获取kafka输出节点的配置信息");
                return null;
            }

            Long kafkaNodeId = optionKafkaOutNode.get().getId();
            List<NodeConfig> kafkaOutNodeConfigList = JSON.parseArray(modelProcDefVersion.getConfigs(), NodeConfig.class).stream().filter(nodeConfig -> nodeConfig.getModelProcNodeId().equals(kafkaNodeId)).collect(Collectors.toList());
            kafkaOutNodeConfigs = JSON.toJSONString(kafkaOutNodeConfigList);
        }
        return kafkaOutNodeConfigs;
    }

    /**
     * 获取某个流程的所有的历史版本
     * @param modelProcDefId
     * @return
     */
    public List<ModelProcDefVersion> getDefVersionList(Long modelProcDefId) {
        LambdaQueryWrapper<ModelProcDefVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelProcDefVersion::getModelProcDefId, modelProcDefId);
        return list(queryWrapper);
    }

    /**
     * 获取某个流程的所有的历史版本
     * @param modelProcDefId
     * @return
     */
    public List<ModelProcDefVersionSimplyDTO> getSimpleyDefVersionList(Long modelProcDefId) {
        LambdaQueryWrapper<ModelProcDefVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ModelProcDefVersion::getContent, ModelProcDefVersion::getVersionName, ModelProcDefVersion::getId);
        queryWrapper.eq(ModelProcDefVersion::getModelProcDefId, modelProcDefId);
        List<ModelProcDefVersion> list = list(queryWrapper);
        return BeanUtils.convert(list, ModelProcDefVersionSimplyDTO.class);
    }

    public Integer maxVersion(Long modelProcDefId) {
        return baseMapper.maxVersion(modelProcDefId);
    }

    /**
     * 根据版本号获取流程版本数据
     *
     * @return
     */
    public ModelProcDefVersion getModelProcDefVersionByVersionId(Long modelProcDefId, Integer versionId) {
        LambdaQueryWrapper<ModelProcDefVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelProcDefVersion::getModelProcDefId, modelProcDefId);
        queryWrapper.eq(ModelProcDefVersion::getVersion, versionId);
        return getOne(queryWrapper);
    }

    public void deleteByModelProcDefId(Long modelProcDefId) {
        LambdaQueryWrapper<ModelProcDefVersion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ModelProcDefVersion::getModelProcDefId, modelProcDefId);
        remove(queryWrapper);
    }

    /**
     * 选择某个流程版本进行恢复
     *
     * @param modelProcDefVersionId
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public ModelProcDef rollBack(Long modelProcDefVersionId) {
        ModelProcDefVersion modelProcDefVersion = getById(modelProcDefVersionId);
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcDefVersion.getModelProcDefId());
        modelProcDef.setContent(resetStatus(modelProcDefVersion.getContent()));
        modelProcDef.setInferType(modelProcDefVersion.getInferType());
        modelProcDef.setDataSourceIds(modelProcDefVersion.getDataSourceIds());
        modelProcDef.setDataViewIds(modelProcDefVersion.getDataViewIds());
        modelProcDef.setChange(true);
        modelProcDef.setCycleTimes(0);
        modelProcDef.setUpdateTime(new Date());
        modelProcDef.setCurrentProcInstanceId(0l);
        // 不更新流程实例id
        modelProcDefService.updateById(modelProcDef);
        // 重置流程实例
        modelProcDefService.resetModelProcDefCurrentInstanceId(modelProcDefVersion.getModelProcDefId());
        // 删除旧的流程参数
        modelProcParamsService.deleteModelProcParams(modelProcDefVersion.getModelProcDefId());
        // 保存新的流程参数
        List<ModelProcParams> params = JSON.parseArray(modelProcDefVersion.getFlowParam(), ModelProcParams.class);
        if (!CollectionUtil.isEmpty(params)) {
            modelProcParamsService.saveBatch(params);
        }
        return modelProcDef;
    }
}