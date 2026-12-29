package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.FlowDirection;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.framework.exception.NoEndChainNodeException;
import com.ikas.ai.framework.flow.*;
import com.ikas.ai.framework.flowLoop.impl.NormalFlowEventLoop;
import com.ikas.ai.framework.flowLoop.impl.PublishFlowEventLoop;
import com.ikas.ai.framework.flowLoop.impl.SubFlowEventLoop;
import com.ikas.ai.framework.model.NodeLine;
import com.ikas.ai.framework.node.ChainNode;
import com.ikas.ai.framework.node.impl.*;
import com.ikas.ai.framework.node.impl.LinearRegression.LinearRegressionNode;
import com.ikas.ai.framework.node.impl.catboost.CatboostBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.catboost.CatboostMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.catboost.CatboostRegressionNode;
import com.ikas.ai.framework.node.impl.cycle.forcycle.ForCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.forcycle.ForCycleFlowNode;
import com.ikas.ai.framework.node.impl.cycle.forcycle.ForCycleFlowStartNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowNode;
import com.ikas.ai.framework.node.impl.cycle.group.GroupCycleFlowStartNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowNode;
import com.ikas.ai.framework.node.impl.cycle.partition.PartitionCycleFlowStartNode;
import com.ikas.ai.framework.node.impl.cycle.whilecycle.WhileCycleFlowEndNode;
import com.ikas.ai.framework.node.impl.cycle.whilecycle.WhileCycleFlowNode;
import com.ikas.ai.framework.node.impl.cycle.whilecycle.WhileCycleFlowStartNode;
import com.ikas.ai.framework.node.impl.dataSource.DataSourceInputNode;
import com.ikas.ai.framework.node.impl.dataSource.DataSourceOutputNode;
import com.ikas.ai.framework.node.impl.dataSource.DataViewInputNode;
import com.ikas.ai.framework.node.impl.dataSource.TimeSeriesDataSourceOutputNode;
import com.ikas.ai.framework.node.impl.decisionTree.DecisionTreeBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.decisionTree.DecisionTreeMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.decisionTree.DecisionTreeRegressionNode;
import com.ikas.ai.framework.node.impl.doris.DorisInputNode;
import com.ikas.ai.framework.node.impl.doris.DorisOutputNode;
import com.ikas.ai.framework.node.impl.expert.*;
import com.ikas.ai.framework.node.impl.input.MeteInputNode;
import com.ikas.ai.framework.node.impl.kafka.KafkaInputNode;
import com.ikas.ai.framework.node.impl.kafka.KafkaOutputNode;
import com.ikas.ai.framework.node.impl.knn.KNNBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.knn.KNNMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.lightgbm.LightgbmBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.lightgbm.LightgbmMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.lightgbm.LightgbmRegressionNode;
import com.ikas.ai.framework.node.impl.logisticRegression.LogisticRegressionBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.logisticRegression.LogisticRegressionMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.lstm.LSTMBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.lstm.LSTMMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.lstm.LSTMRegressionNode;
import com.ikas.ai.framework.node.impl.lstm.LSTMTimeSeriesNode;
import com.ikas.ai.framework.node.impl.mlp.MLPBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.mlp.MLPMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.mlp.MLPRegressionNode;
import com.ikas.ai.framework.node.impl.nativeBayes.NativeBayesBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.nativeBayes.NativeBayesMutilclassClassificationNode;
import com.ikas.ai.framework.node.impl.randomForest.RandomForestBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.randomForest.RandomForestMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.route.DataRouteAlgorithmNode;
import com.ikas.ai.framework.node.impl.smartWarn.*;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowInputNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowNode;
import com.ikas.ai.framework.node.impl.subFlow.SubFlowOutputNode;
import com.ikas.ai.framework.node.impl.svm.SVMBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.svm.SVMMulticlassClassificationNode;
import com.ikas.ai.framework.node.impl.sync.SyncInput;
import com.ikas.ai.framework.node.impl.sync.SyncOutput;
import com.ikas.ai.framework.node.impl.xgboost.XgboostBinaryClassificationNode;
import com.ikas.ai.framework.node.impl.xgboost.XgboostMultiClassClassificationNode;
import com.ikas.ai.framework.node.impl.xgboost.XgboostRegressionNode;
import com.ikas.ai.framework.node.impl.zhjp.*;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.listener.*;
import com.ikas.ai.server.module.flow.model.*;
import com.ikas.ai.server.module.flow.model.dto.PublishProcDTO;
import com.ikas.ai.utils.CharacterReplaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 流程相关的服务类
 * @Author: qi.yilai
 * @Date: 2022/8/22 10:49
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class FlowService {

    @Resource
    private NormalFlowEventLoop normalFlowEventLoop;

    @Resource
    private PublishFlowEventLoop publishFlowEventLoop;

    @Resource
    private SubFlowEventLoop subFlowEventLoop;

    @Autowired
    @Lazy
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
    private ModelProcNodeExecService modelProcNodeExecService;

    @Autowired
    private ModelProcNodeHistoryService modelProcNodeHistoryService;

    @Autowired
    private FlowChangedListener flowChangedListener;

    @Resource
    private CycleFullFlowChangedListener cycleFullFlowChangedListener;

    @Autowired
    private FlowChangedPublishListener flowChangedPublishListener;

    @Autowired
    private FlowLogListener flowLogListener;

    @Autowired
    private NodeChangedListener nodeChangedListener;

    @Autowired
    private NodeLogListener nodeLogListener;

    @Autowired
    private FlowFinishPushMqListener flowFinishPushMqListener;

    @Autowired
    private AppFinishLogSaveListener appFinishLogSaveListener;

    @Resource
    private FlowPersistAppParamsListener flowPersistAppParamsListener;

    @Autowired
    private PublishModelProcService publishModelProcService;

    @Autowired
    private SysTenantResourceServiceImpl sysTenantResourceService;

    @Autowired
    private ModelProcParamsService modelProcParamsService;

    @Value(value = "${flow.algorithm.node.remoteHost}")
    private String remoteHost;

    @Value(value = "${spring.cloud.nacos.discovery.group}")
    private String group;

    private static final String PUBLISH_PROC_KEY = "publish:proc:instances:";
    private static final String MODEL_PATH_DIR = "model_path_dir";
    private static final String TENANT_ID = "tenantId";
    private static final String APP_ID = "appId";

    /**
     * 启动流程
     */
    public long startFlow(long flowId, long userId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        // 节点配置
        List<NodeConfig> nodeConfigs = nodeConfigService.getNodeConfigsByProcDefId(flowId);
        // 节点连线
        List<ModelProcNodeLine> lines = modelProcNodeLineService.getLinesByProcDefId(flowId);

        ModelProcInstance modelProcInstance = createFullFlow(userId, modelProcDef, nodes, nodeConfigs, lines);
        // 保存最新的流程实例id
        modelProcDef.setCurrentProcInstanceId(modelProcInstance.getId());
        modelProcDefService.updateById(modelProcDef);

        //保存
        List<ModelProcNodeHistory> historyList = nodes.stream().map(node -> createProcNodeHistory(node, flowId, modelProcInstance)).collect(Collectors.toList());
        modelProcNodeHistoryService.saveBatch(historyList);
        return modelProcInstance.getId();
    }

    /**
     * 启动流程
     */
    public long startFlow(long flowId, String nodeId, long userId) throws NoEndChainNodeException {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        // 节点配置
        List<NodeConfig> nodeConfigs = nodeConfigService.getNodeConfigsByProcDefId(flowId);
        // 节点连线
        List<ModelProcNodeLine> lines = modelProcNodeLineService.getLinesByProcDefId(flowId);

        List<ModelProcNodeExec> execs = modelProcNodeExecService.selectByInstanceId(modelProcDef.getCurrentProcInstanceId());

        ModelProcInstance modelProcInstance;
        // 第一次执行
        if (modelProcDef.getCurrentProcInstanceId() == 0 || Objects.isNull(modelProcInstanceService.getCurrentModelProcInstance(flowId))) {
            modelProcInstance = createPartFlow(userId, modelProcDef, nodes, nodeConfigs, lines, nodeId);
            // 保存最新的流程实例id
            modelProcDef.setCurrentProcInstanceId(modelProcInstance.getId());
            modelProcDefService.updateById(modelProcDef);
        } else {
            modelProcInstance = createPartFlow(execs, modelProcDef, nodes, nodeConfigs, lines, nodeId);
        }
        modelProcNodeHistoryService.removeProcNodeHistory(flowId, modelProcDef.getCurrentProcInstanceId());
        //保存
        List<ModelProcNodeHistory> historyList = nodes.stream().map(node -> createProcNodeHistory(node, flowId, modelProcInstance)).collect(Collectors.toList());
        modelProcNodeHistoryService.saveBatch(historyList);
        return modelProcInstance.getId();
    }

    /**
     * 启动从缓存节点开始执行流程
     */
    public long startFromCachedFlow(long flowId, long userId) throws NoEndChainNodeException {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        // 节点配置
        List<NodeConfig> nodeConfigs = nodeConfigService.getNodeConfigsByProcDefId(flowId);
        // 节点连线
        List<ModelProcNodeLine> lines = modelProcNodeLineService.getLinesByProcDefId(flowId);

        List<ModelProcNodeExec> execs = modelProcNodeExecService.selectByInstanceId(modelProcDef.getCurrentProcInstanceId());

        ModelProcInstance modelProcInstance;
        // 第一次执行
        if (modelProcDef.getCurrentProcInstanceId() == 0 || Objects.isNull(modelProcInstanceService.getCurrentModelProcInstance(flowId))) {
            modelProcInstance = createPartFromCachedFlow(userId, modelProcDef, nodes, nodeConfigs, lines);
            // 保存最新的流程实例id
            modelProcDef.setCurrentProcInstanceId(modelProcInstance.getId());
            modelProcDefService.updateById(modelProcDef);
        } else {
            modelProcInstance = createPartFromCachedFlow(execs, modelProcDef, nodes, nodeConfigs, lines);
        }
        modelProcNodeHistoryService.removeProcNodeHistory(flowId, modelProcDef.getCurrentProcInstanceId());
        //保存
        List<ModelProcNodeHistory> historyList = nodes.stream().map(node -> createProcNodeHistory(node, flowId, modelProcInstance)).collect(Collectors.toList());
        modelProcNodeHistoryService.saveBatch(historyList);
        return modelProcInstance.getId();
    }

    private ModelProcNodeHistory createProcNodeHistory(ModelProcNode node, long flowId, ModelProcInstance modelProcInstance) {
        ModelProcNodeHistory modelProcNodeHistory = new ModelProcNodeHistory();
        modelProcNodeHistory.setModelProcDefId(flowId);
        modelProcNodeHistory.setModelProcInstanceId(modelProcInstance.getId());
        modelProcNodeHistory.setModelProcNodeTypeId(node.getModelProcNodeTypeId());
        modelProcNodeHistory.setModelProcNodeId(node.getId());
        modelProcNodeHistory.setModelProcNodeTypeName(node.getModelProcNodeTypeName());
        modelProcNodeHistory.setName(node.getName());
        modelProcNodeHistory.setInstanceId(node.getInstanceId());
        modelProcNodeHistory.setDescription(node.getDescription());
        return modelProcNodeHistory;
    }

    /**
     * 暂停流程
     *
     * @param modelProcInstanceId
     * @return
     */
    public boolean stopFlow(long modelProcInstanceId) {
        return normalFlowEventLoop.stopFlow(modelProcInstanceId);
    }

    /**
     * 暂停流程
     *
     * @param modelProcInstanceId
     * @return
     */
    public boolean stopPublishFlow(long modelProcInstanceId) {
        return publishFlowEventLoop.stopFlow(modelProcInstanceId);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcInstanceId
     * @return
     */
    public boolean isExecuting(long modelProcInstanceId) {
        return normalFlowEventLoop.isExecuting(modelProcInstanceId);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcInstanceId
     * @return
     */
    public boolean isPublishExecuting(long modelProcInstanceId) {
        return publishFlowEventLoop.isExecuting(modelProcInstanceId);
    }

    /**
     * 判断是否正在执行
     *
     * @param modelProcDefId
     * @return
     */
    public boolean isExecutingForProcDef(long modelProcDefId) {
        return normalFlowEventLoop.isExecutingForId(modelProcDefId);
    }

    /**
     * 停止流程某个节点
     * @param flowId
     * @param instanceId
     * @return
     */
    public boolean stopFlowForNode(long flowId, String instanceId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        boolean isExecuting = normalFlowEventLoop.isExecutingForId(flowId);
        if (!isExecuting) {
            throw new BusinessException(String.format("该流程处于未执行状态"));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        Optional<ModelProcNode> optionalModelProcNode = nodes.stream().filter(node -> node.getInstanceId().equals(instanceId)).findFirst();
        if (!optionalModelProcNode.isPresent()) {
            throw new BusinessException(String.format("流程不存在该节点，instanceId=%s", instanceId));
        }
        return normalFlowEventLoop.stopNode(modelProcDef.getCurrentProcInstanceId(), optionalModelProcNode.get().getId());
    }

    /**
     * 停止至某个节点
     * @param flowId
     * @param instanceId
     * @return
     */
    public Map<String, Boolean> stopFlowToNode(long flowId, String instanceId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        boolean isExecuting = normalFlowEventLoop.isExecutingForId(flowId);
        if (!isExecuting) {
            throw new BusinessException(String.format("该流程处于未执行状态"));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        Optional<ModelProcNode> optionalModelProcNode = nodes.stream().filter(node -> node.getInstanceId().equals(instanceId)).findFirst();
        if (!optionalModelProcNode.isPresent()) {
            throw new BusinessException(String.format("流程不存在该节点，instanceId=%s", instanceId));
        }
        Map<Long, String> id2InstanceId = nodes.stream().collect(Collectors.toMap(ModelProcNode::getId, ModelProcNode::getInstanceId));
        Map<Long, Boolean> result = normalFlowEventLoop.stopToNode(modelProcDef.getCurrentProcInstanceId(), optionalModelProcNode.get().getId());
        Map<String, Boolean> resultMap = Maps.newHashMap();
        for (Map.Entry<Long, Boolean> entry : result.entrySet()) {
            resultMap.put(id2InstanceId.get(entry.getKey()), entry.getValue());
        }
        return resultMap;
    }

    /**
     * 从某个节点停止执行
     * @param flowId
     * @param instanceId
     * @return
     */
    public Map<String, Boolean> stopFlowFromNode(long flowId, String instanceId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        boolean isExecuting = normalFlowEventLoop.isExecutingForId(flowId);
        if (!isExecuting) {
            throw new BusinessException(String.format("该流程处于未执行状态"));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        Optional<ModelProcNode> optionalModelProcNode = nodes.stream().filter(node -> node.getInstanceId().equals(instanceId)).findFirst();
        if (!optionalModelProcNode.isPresent()) {
            throw new BusinessException(String.format("流程不存在该节点，instanceId=%s", instanceId));
        }
        Map<Long, String> id2InstanceId = nodes.stream().collect(Collectors.toMap(ModelProcNode::getId, ModelProcNode::getInstanceId));
        Map<Long, Boolean> result = normalFlowEventLoop.stopFromNode(modelProcDef.getCurrentProcInstanceId(), optionalModelProcNode.get().getId());
        Map<String, Boolean> resultMap = Maps.newHashMap();
        for (Map.Entry<Long, Boolean> entry : result.entrySet()) {
            resultMap.put(id2InstanceId.get(entry.getKey()), entry.getValue());
        }
        return resultMap;
    }

    /**
     * 批量流程某个节点
     * @param flowId
     * @param instanceIds
     * @return
     */
    public Map<String, Boolean> stopFlowForNodes(long flowId, List<String> instanceIds) {
        ModelProcDef modelProcDef = modelProcDefService.getById(flowId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException(String.format("流程不存在，id=%d", flowId));
        }
        boolean isExecuting = normalFlowEventLoop.isExecutingForId(flowId);
        if (!isExecuting) {
            throw new BusinessException(String.format("该流程处于未执行状态"));
        }
        // 节点
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(flowId);
        List<ModelProcNode> modelProcNodes = nodes.stream().filter(node -> instanceIds.contains(node.getInstanceId())).collect(Collectors.toList());
        Map<String, ModelProcNode> instanceId2NodeMap = modelProcNodes.stream().collect(Collectors.toMap(ModelProcNode::getInstanceId, Function.identity()));
        Map<Long, String> id2InstanceId = modelProcNodes.stream().collect(Collectors.toMap(ModelProcNode::getId, ModelProcNode::getInstanceId));

        if (modelProcNodes.size() != instanceIds.size()) {
            for (String instanceId : instanceIds) {
                ModelProcNode modelProcNode = instanceId2NodeMap.get(instanceId);
                if (Objects.isNull(modelProcNode)) {
                    throw new BusinessException(String.format("流程不存在该节点，instanceId=%s", instanceId));
                }
            }
        }
        List<Long> nodeIds = modelProcNodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
        Map<Long, Boolean> result = normalFlowEventLoop.stopNode(modelProcDef.getCurrentProcInstanceId(), nodeIds);
        Map<String, Boolean> resultMap = Maps.newHashMap();
        for (Map.Entry<Long, Boolean> entry : result.entrySet()) {
            resultMap.put(id2InstanceId.get(entry.getKey()), entry.getValue());
        }
        return resultMap;
    }

    /**
     * 构建流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createFullFlow(long userId, ModelProcDef modelProcDef, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines) {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
        JSONObject flowResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
        Map<String, Object> globalProperties = modelProcParamsService.getParams(modelProcDef.getId());

        CalculateType type = CalculateType.of(modelProcDef.getCalcType());
        ModelProcInstance modelProcInstance;
        Flow flow;

        if (modelProcDef.getCycleTimes() > 1) {
            modelProcInstance = modelProcInstanceService.insert(modelProcDef, FlowType.CYCLE_FULL_FLOW, userId);
            flow = new CycleFullFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, modelProcDef.getCycleTimes(), type);
        } else {
            modelProcInstance = modelProcInstanceService.insert(modelProcDef, FlowType.FULL, userId);
            flow = new FullFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, type);
        }

        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNode(flow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
            algorithmNodes.add(algorithmNode);
        });

        createChainNode(flow, algorithmNodes, lines);
        updateModelProcInstance(flow, modelProcInstance);
        flowRegisterListener(flow);
        normalFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }

    /**
     * 更新开始节点和结束节点
     *
     * @param flow
     * @param modelProcInstance
     */
    private void updateModelProcInstance(Flow flow, ModelProcInstance modelProcInstance) {
        String startIds = StringUtils.join(flow.startNodes().stream().map(node -> node.getCurrentNode().nodeId()).collect(Collectors.toList()), ",");
        String endIds = StringUtils.join(flow.endNodes().stream().map(node -> node.getCurrentNode().nodeId()).collect(Collectors.toList()), ",");
        modelProcInstance.setStartNodeId(startIds);
        modelProcInstance.setEndNodeId(endIds);
        modelProcInstanceService.updateById(modelProcInstance);
    }

    /**
     * 构建流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createPartFlow(long userId, ModelProcDef modelProcDef, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines, String endNodeId) throws NoEndChainNodeException {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
        Map<String, ModelProcNode> id2ProcNodeMap = nodes.stream().collect(Collectors.toMap(ModelProcNode::getInstanceId, Function.identity()));
        ModelProcNode endNode = id2ProcNodeMap.get(endNodeId);
        if (Objects.isNull(endNode)) {
            throw new BusinessException(String.format("无法找到结束节点:%s", endNodeId));
        }

        // 流程实例 ModelProcInstance
        ModelProcInstance modelProcInstance = modelProcInstanceService.insert(modelProcDef, FlowType.PART, userId);
        JSONObject flowResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
        Map<String, Object> globalProperties = modelProcParamsService.getParams(modelProcDef.getId());
        CalculateType calcType = CalculateType.of(modelProcDef.getCalcType());
        PartFlow flow = new PartFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, calcType);

        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNode(flow, modelProcInstance, nodes, node, nodeConfigsMap, lines, endNode);
            algorithmNodes.add(algorithmNode);
        });

        Map<Long, ChainNode> chainNodeMap = createChainNode(flow, algorithmNodes, lines);
        fillChainEndNode(flow, chainNodeMap, nodes, endNode);
        updateModelProcInstance(flow, modelProcInstance);

        flowRegisterListener(flow);
        normalFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }

    /**
     * 构建流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createPartFlow(List<ModelProcNodeExec> execs, ModelProcDef modelProcDef, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines, String endNodeId) throws NoEndChainNodeException {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
        Map<Long, ModelProcNodeExec> nodeExecMap = execs.stream().collect(Collectors.toMap(ModelProcNodeExec::getModelProcNodeId, Function.identity()));
        Map<String, ModelProcNode> id2ProcNodeMap = nodes.stream().collect(Collectors.toMap(ModelProcNode::getInstanceId, Function.identity()));
        ModelProcNode endNode = id2ProcNodeMap.get(endNodeId);
        if (Objects.isNull(endNode)) {
            throw new BusinessException(String.format("无法找到结束节点:%s", endNodeId));
        }

        // 流程实例 ModelProcInstance
        ModelProcInstance modelProcInstance = modelProcInstanceService.getCurrentModelProcInstance(modelProcDef.getId());
        JSONObject flowResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
        Map<String, Object> globalProperties = modelProcParamsService.getParams(modelProcDef.getId());
        CalculateType type = CalculateType.of(modelProcDef.getCalcType());
        PartFlow flow = new PartFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, type);

        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNode(nodeExecMap, flow, modelProcInstance, nodes, node, nodeConfigsMap, lines, endNode);
            algorithmNodes.add(algorithmNode);
        });

        Map<Long, ChainNode> chainNodeMap = createChainNode(flow, algorithmNodes, lines);
        fillChainEndNode(flow, chainNodeMap, nodes, endNode);
        modelProcInstance.setFlowType(FlowType.PART.name());
        updateModelProcInstance(flow, modelProcInstance);

        flowRegisterListener(flow);
        normalFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }

    /**
     * 给主流程填充最后结束节点
     *
     * @param flow
     * @param chainNodeMap
     * @param nodes
     * @param endNode
     * @throws NoEndChainNodeException
     */
    private void fillChainEndNode(PartFlow flow, Map<Long, ChainNode> chainNodeMap, List<ModelProcNode> nodes, ModelProcNode endNode) throws NoEndChainNodeException {
        if (endNode.isRootNode()) {
            flow.setCurrentEndNode(endNode.getId());
        } else {
            List<Long> nodeIds = endNode.getParentIds();
            for (Long endNodeId : nodeIds) {
                if (chainNodeMap.containsKey(endNodeId)) {
                    Map<Long, ModelProcNode> modelProcNodeMap = nodes.stream().collect(Collectors.toMap(ModelProcNode::getId, Function.identity()));
                    endNode = modelProcNodeMap.get(endNode.getParentId());
                    if (Objects.isNull(endNode)) {
                        throw new RuntimeException(String.format("无法找到结束节点:%s", endNodeId));
                    }
                    flow.setCurrentEndNode(endNode.getId());
                }
            }
        }
    }

    private void flowRegisterListener(Flow flow) {
        if (!SubFlow.class.isAssignableFrom(flow.getClass())) {
            // 不记录子流程日志
            flow.addListener(flowLogListener);
            if (CycleFullFlow.class.isAssignableFrom(flow.getClass())) {
                flow.addListener(cycleFullFlowChangedListener);
            } else {
                flow.addListener(flowChangedListener);
            }
        }
    }

    private void publishFlowRegisterListener(Flow flow) {
        flow.addListener(flowLogListener);
        flow.addListener(flowChangedPublishListener);
        flow.addListener(flowFinishPushMqListener);
        if (flow.type() == FlowType.BATCH_FULL_FLOW) {
            flow.addListener(appFinishLogSaveListener);
        }
        if (flow.type() == FlowType.INFERENCE) {
            flow.addListener(flowPersistAppParamsListener);
        }
    }

    private void nodeRegisterListener(AbstractAlgorithmNode node) {
        node.addListener(nodeLogListener);
        node.addListener(nodeChangedListener);
    }

    /**
     * 创建节点（一般用于执行全流程）
     *
     * @param flow
     * @param modelProcInstance
     * @param modelProcNode
     * @param nodeConfigsMap
     * @return
     */
    private AbstractAlgorithmNode createNode(Flow flow, ModelProcInstance modelProcInstance, List<ModelProcNode> nodes, ModelProcNode modelProcNode, Map<Long, List<NodeConfig>> nodeConfigsMap, List<ModelProcNodeLine> lines) {
        ModelProcNodeExec modelProcNodeExec = modelProcNodeExecService.saveModelProcNodeExec(modelProcInstance, modelProcNode);

        // 构建节点实例
        if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())) {
            // 子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            SubFullFlow subFullFlow = new SubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateSubFlowNode(flow, subFullFlow, modelProcNodeExec, modelProcNode);
            subFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFullFlow, algorithmNodes, lines);
            flowRegisterListener(subFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.FOR_CYCLE.getCode())) {
            // for循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            ForCycleSubFullFlow forCycleSubFullFlow = new ForCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateForCycleSubFlowNode(flow, forCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            forCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(forCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(forCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(forCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.WHILE_CYCLE.getCode())) {
            // while循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            WhileCycleSubFullFlow whileCycleSubFullFlow = new WhileCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateWhileCycleSubFlowNode(flow, whileCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            whileCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(whileCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(whileCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(whileCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.GROUP_CYCLE.getCode())) {
            // 分组循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            GroupCycleSubFullFlow groupCycleSubFullFlow = new GroupCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateGroupCycleSubFlowNode(flow, groupCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            groupCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(groupCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(groupCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(groupCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.PARTITION_CYCLE.getCode())) {
            // 分块循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            PartitionCycleSubFullFlow partitionCycleSubFullFlow = new PartitionCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreatePartitionCycleSubFlowNode(flow, partitionCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            partitionCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(partitionCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(partitionCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(partitionCycleSubFullFlow);
            return algorithmNode;
        }  else {
            // 非子流程
            List<NodeConfig> configs = nodeConfigsMap.get(modelProcNode.getId());
            if (CollectionUtils.isEmpty(configs)) {
                configs = Lists.newArrayList();
            }
            return doCreateNode(flow, modelProcNodeExec, modelProcNode, configs, modelProcInstance.getTenantId(), modelProcInstance.getModelProcDefId());
        }
    }


    /**
     * 发布创建节点（一般用于执行全流程）
     *
     * @param flow
     * @param modelProcInstance
     * @param publishModelProc
     * @param nodes
     * @param modelProcNode
     * @param nodeConfigsMap
     * @param lines
     * @return
     */
    private AbstractAlgorithmNode createNodeForPublish(Flow flow, ModelProcInstance modelProcInstance, PublishModelProc publishModelProc, List<ModelProcNode> nodes, ModelProcNode modelProcNode, Map<Long, List<NodeConfig>> nodeConfigsMap, List<ModelProcNodeLine> lines) {
        ModelProcNodeExec modelProcNodeExec = modelProcNodeExecService.saveModelProcNodeExecForPublish(modelProcInstance, modelProcNode, publishModelProc);

        // 构建节点实例
        if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())) {
            // 子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            SubFullFlow subFullFlow = new SubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, flow.appId(), modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateSubFlowNode(flow, subFullFlow, modelProcNodeExec, modelProcNode);
            subFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNodeForPublish(subFullFlow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFullFlow, algorithmNodes, lines);
            flowRegisterListener(subFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.FOR_CYCLE.getCode())) {
            // for循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            ForCycleSubFullFlow forCycleSubFullFlow = new ForCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, flow.appId(), modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateForCycleSubFlowNode(flow, forCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            forCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNodeForPublish(forCycleSubFullFlow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(forCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(forCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.WHILE_CYCLE.getCode())) {
            // while循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            WhileCycleSubFullFlow whileCycleSubFullFlow = new WhileCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, flow.appId(), modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateWhileCycleSubFlowNode(flow, whileCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            whileCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNodeForPublish(whileCycleSubFullFlow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(whileCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(whileCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.GROUP_CYCLE.getCode())) {
            // while循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            GroupCycleSubFullFlow groupCycleSubFullFlow = new GroupCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, flow.appId(), modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreateGroupCycleSubFlowNode(flow, groupCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            groupCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNodeForPublish(groupCycleSubFullFlow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(groupCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(groupCycleSubFullFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.PARTITION_CYCLE.getCode())) {
            // 分块循环子流程
            Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
            PartitionCycleSubFullFlow partitionCycleSubFullFlow = new PartitionCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, flow.appId(), modelProcNode.getId(), globalProperties);
            AbstractAlgorithmNode algorithmNode = doCreatePartitionCycleSubFlowNode(flow, partitionCycleSubFullFlow, modelProcNodeExec, modelProcNode);
            partitionCycleSubFullFlow.setOwner(flow);

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNodeForPublish(partitionCycleSubFullFlow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(partitionCycleSubFullFlow, algorithmNodes, lines);
            flowRegisterListener(partitionCycleSubFullFlow);
            return algorithmNode;
        } else {
            // 非子流程
            List<NodeConfig> configs = nodeConfigsMap.get(modelProcNode.getId());
            if (CollectionUtils.isEmpty(configs)) {
                configs = Lists.newArrayList();
            }
            return doCreateNode(flow, modelProcNodeExec, modelProcNode, configs, modelProcInstance.getTenantId(), publishModelProc.getId());
        }
    }

    /**
     * 创建算法节点（创建分步流程，针对从未执行过流程）
     *
     * @param flow
     * @param modelProcInstance
     * @param nodes
     * @param modelProcNode
     * @param nodeConfigsMap
     * @param lines
     * @param toEndNode
     * @return
     */
    private AbstractAlgorithmNode createNode(Flow flow, ModelProcInstance modelProcInstance, List<ModelProcNode> nodes, ModelProcNode modelProcNode, Map<Long, List<NodeConfig>> nodeConfigsMap, List<ModelProcNodeLine> lines, ModelProcNode toEndNode) {
        ModelProcNodeExec modelProcNodeExec = modelProcNodeExecService.saveModelProcNodeExec(modelProcInstance, modelProcNode);
        // 构建节点实例
        if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())) {
            SubFlow subFlow;
            AbstractAlgorithmNode algorithmNode;

            if (toEndNode.containParentId(modelProcNode.getId())) {
                // 子分步流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow = new SubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            } else {
                // 子全流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow  = new SubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            }

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFlow, algorithmNodes, lines);
            if (subFlow instanceof SubPartFlow) {
                try {
                    ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                } catch (NoEndChainNodeException e) {
                    throw new BusinessException("找不到结束节点");
                }
            }
            flowRegisterListener(subFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.FOR_CYCLE.getCode())) {
            SubFlow subFlow;
            AbstractAlgorithmNode algorithmNode;

            if (toEndNode.containParentId(modelProcNode.getId())) {
                // 子分步流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow = new ForCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateForCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            } else {
                // 子全流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow  = new ForCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateForCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            }

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFlow, algorithmNodes, lines);
            if (subFlow instanceof SubPartFlow) {
                try {
                    ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                } catch (NoEndChainNodeException e) {
                    throw new BusinessException("找不到结束节点");
                }
            }
            flowRegisterListener(subFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.WHILE_CYCLE.getCode())) {
            SubFlow subFlow;
            AbstractAlgorithmNode algorithmNode;

            if (toEndNode.containParentId(modelProcNode.getId())) {
                // 子分步流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow = new WhileCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateWhileCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            } else {
                // 子全流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow  = new WhileCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateWhileCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            }

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFlow, algorithmNodes, lines);
            if (subFlow instanceof SubPartFlow) {
                try {
                    ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                } catch (NoEndChainNodeException e) {
                    throw new BusinessException("找不到结束节点");
                }
            }
            flowRegisterListener(subFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.GROUP_CYCLE.getCode())) {
            SubFlow subFlow;
            AbstractAlgorithmNode algorithmNode;

            if (toEndNode.containParentId(modelProcNode.getId())) {
                // 子分步流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow = new GroupCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateGroupCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            } else {
                // 子全流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow  = new GroupCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateGroupCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            }

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFlow, algorithmNodes, lines);
            if (subFlow instanceof SubPartFlow) {
                try {
                    ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                } catch (NoEndChainNodeException e) {
                    throw new BusinessException("找不到结束节点");
                }
            }
            flowRegisterListener(subFlow);
            return algorithmNode;
        } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.PARTITION_CYCLE.getCode())) {
            SubFlow subFlow;
            AbstractAlgorithmNode algorithmNode;

            if (toEndNode.containParentId(modelProcNode.getId())) {
                // 子分步流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow = new PartitionCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreatePartitionCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            } else {
                // 子全流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                subFlow  = new PartitionCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreatePartitionCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                subFlow.setOwner(flow);
            }

            List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
            nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                AbstractAlgorithmNode subAlgorithmNode = createNode(subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                algorithmNodes.add(subAlgorithmNode);
            });

            createChainNode(subFlow, algorithmNodes, lines);
            if (subFlow instanceof SubPartFlow) {
                try {
                    ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                } catch (NoEndChainNodeException e) {
                    throw new BusinessException("找不到结束节点");
                }
            }
            flowRegisterListener(subFlow);
            return algorithmNode;
        } else {
            // 非子流程
            List<NodeConfig> configs = nodeConfigsMap.get(modelProcNode.getId());
            if (CollectionUtils.isEmpty(configs)) {
                configs = Lists.newArrayList();
            }
            return doCreateNode(flow, modelProcNodeExec, modelProcNode, configs, modelProcInstance.getTenantId(), modelProcInstance.getModelProcDefId());
        }
    }

    /**
     * 根据已经存在记录创建节点(一般用于从缓存开始执行)
     *
     * @param nodeExecMap
     * @param flow
     * @param modelProcInstance
     * @param nodes
     * @param modelProcNode
     * @param nodeConfigsMap
     * @param lines
     * @return
     */
    private AbstractAlgorithmNode createNode(Map<Long, ModelProcNodeExec> nodeExecMap, Flow flow, ModelProcInstance modelProcInstance, List<ModelProcNode> nodes, ModelProcNode modelProcNode, Map<Long, List<NodeConfig>> nodeConfigsMap, List<ModelProcNodeLine> lines) {
        // 构建节点实例
        ModelProcNodeExec modelProcNodeExec = nodeExecMap.get(modelProcNode.getId());
        if (Objects.nonNull(modelProcNodeExec)) {

            AbstractAlgorithmNode algorithmNode;
            if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())) {
                // 子流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                SubFullFlow subFullFlow = new SubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateSubFlowNode(flow, subFullFlow, modelProcNodeExec, modelProcNode);
                subFullFlow.setOwner(flow);

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFullFlow, algorithmNodes, lines);
                flowRegisterListener(subFullFlow);
                return algorithmNode;
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.FOR_CYCLE.getCode())) {
                // for循环子流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                ForCycleSubFullFlow forCycleSubFullFlow = new ForCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateForCycleSubFlowNode(flow, forCycleSubFullFlow, modelProcNodeExec, modelProcNode);
                forCycleSubFullFlow.setOwner(flow);

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, forCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(forCycleSubFullFlow, algorithmNodes, lines);
                flowRegisterListener(forCycleSubFullFlow);
                return algorithmNode;
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.WHILE_CYCLE.getCode())) {
                // while循环子流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                WhileCycleSubFullFlow whileCycleSubFullFlow = new WhileCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateWhileCycleSubFlowNode(flow, whileCycleSubFullFlow, modelProcNodeExec, modelProcNode);
                whileCycleSubFullFlow.setOwner(flow);

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, whileCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(whileCycleSubFullFlow, algorithmNodes, lines);
                flowRegisterListener(whileCycleSubFullFlow);
                return algorithmNode;
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.GROUP_CYCLE.getCode())) {
                // 分组循环子流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                GroupCycleSubFullFlow groupCycleSubFullFlow = new GroupCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreateGroupCycleSubFlowNode(flow, groupCycleSubFullFlow, modelProcNodeExec, modelProcNode);
                groupCycleSubFullFlow.setOwner(flow);

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, groupCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(groupCycleSubFullFlow, algorithmNodes, lines);
                flowRegisterListener(groupCycleSubFullFlow);
                return algorithmNode;
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.PARTITION_CYCLE.getCode())) {
                // 分组循环子流程
                Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                PartitionCycleSubFullFlow partitionCycleSubFullFlow = new PartitionCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                algorithmNode = doCreatePartitionCycleSubFlowNode(flow, partitionCycleSubFullFlow, modelProcNodeExec, modelProcNode);
                partitionCycleSubFullFlow.setOwner(flow);

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, partitionCycleSubFullFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(partitionCycleSubFullFlow, algorithmNodes, lines);
                flowRegisterListener(partitionCycleSubFullFlow);
                return algorithmNode;
            }  else {
                List<NodeConfig> configs = nodeConfigsMap.get(modelProcNode.getId());
                if (CollectionUtils.isEmpty(configs)) {
                    configs = Lists.newArrayList();
                }
                algorithmNode = doCreateNode(flow, modelProcNodeExec, modelProcNode, configs, modelProcInstance.getTenantId(), modelProcInstance.getModelProcDefId());
            }
            algorithmNode.setPreviousResult(JSON.parse(Optional.ofNullable(modelProcNodeExec.getInputData()).orElse("{}")));
            algorithmNode.setResult(JSON.parse(Optional.ofNullable(modelProcNodeExec.getOutputData()).orElse("{}")));
            algorithmNode.setStatus(AlgorithmNodeStatus.of(modelProcNodeExec.getStatus()));
            algorithmNode.setProps(JSON.parseObject(Optional.ofNullable(modelProcNodeExec.getProps()).orElse("{}")));
            return algorithmNode;
        } else {
            return createNode(flow, modelProcInstance, nodes, modelProcNode, nodeConfigsMap, lines);
        }
    }

    /**
     * 根据已经存在记录创建节点(创建分步流程使用)
     *
     * @param nodeExecMap
     * @param flow
     * @param modelProcInstance
     * @param modelProcNode
     * @param nodeConfigsMap
     * @param toEndNode
     * @return
     */
    private AbstractAlgorithmNode createNode(Map<Long, ModelProcNodeExec> nodeExecMap, Flow flow, ModelProcInstance modelProcInstance, List<ModelProcNode> nodes, ModelProcNode modelProcNode, Map<Long, List<NodeConfig>> nodeConfigsMap, List<ModelProcNodeLine> lines, ModelProcNode toEndNode) {
        // 构建节点实例
        ModelProcNodeExec modelProcNodeExec = nodeExecMap.get(modelProcNode.getId());
        if (Objects.nonNull(modelProcNodeExec)) {
            AbstractAlgorithmNode algorithmNode;
            // 构建节点实例
            if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())) {
                SubFlow subFlow;
                if (toEndNode.containParentId(modelProcNode.getId())) {
                    // 子分步流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow = new SubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                } else {
                    // 子全流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow  = new SubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                }

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFlow, algorithmNodes, lines);
                if (subFlow instanceof SubPartFlow) {
                    try {
                        ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                    } catch (NoEndChainNodeException e) {
                        throw new BusinessException("找不到结束节点");
                    }
                }
                flowRegisterListener(subFlow);
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.FOR_CYCLE.getCode())) {
                SubFlow subFlow;
                if (toEndNode.containParentId(modelProcNode.getId())) {
                    // 子分步流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow = new ForCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateForCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                } else {
                    // 子全流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow  = new ForCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateForCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                }

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFlow, algorithmNodes, lines);
                if (subFlow instanceof SubPartFlow) {
                    try {
                        ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                    } catch (NoEndChainNodeException e) {
                        throw new BusinessException("找不到结束节点");
                    }
                }
                flowRegisterListener(subFlow);
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.WHILE_CYCLE.getCode())) {
                SubFlow subFlow;
                if (toEndNode.containParentId(modelProcNode.getId())) {
                    // 子分步流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow = new WhileCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateWhileCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                } else {
                    // 子全流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow  = new WhileCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateWhileCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                }

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFlow, algorithmNodes, lines);
                if (subFlow instanceof SubPartFlow) {
                    try {
                        ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                    } catch (NoEndChainNodeException e) {
                        throw new BusinessException("找不到结束节点");
                    }
                }
                flowRegisterListener(subFlow);
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.GROUP_CYCLE.getCode())) {
                SubFlow subFlow;
                if (toEndNode.containParentId(modelProcNode.getId())) {
                    // 子分步流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow = new GroupCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateGroupCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                } else {
                    // 子全流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow  = new GroupCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreateGroupCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                }

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFlow, algorithmNodes, lines);
                if (subFlow instanceof SubPartFlow) {
                    try {
                        ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                    } catch (NoEndChainNodeException e) {
                        throw new BusinessException("找不到结束节点");
                    }
                }
                flowRegisterListener(subFlow);
            } else if (modelProcNode.getModelProcNodeTypeName().equals(NodeType.PARTITION_CYCLE.getCode())) {
                SubFlow subFlow;
                if (toEndNode.containParentId(modelProcNode.getId())) {
                    // 子分步流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow = new PartitionCycleSubPartFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreatePartitionCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                } else {
                    // 子全流程
                    Map<String, Object> globalProperties = modelProcParamsService.getParams(flow.getFlowId());
                    subFlow  = new PartitionCycleSubFullFlow(flow.getProjectId(), flow.getName() + "-" + modelProcNode.getName(), flow.getFlowId(), modelProcInstance.getId(), modelProcInstance.getTenantId(), remoteHost, modelProcNode.getId(), globalProperties);
                    algorithmNode = doCreatePartitionCycleSubFlowNode(flow, subFlow, modelProcNodeExec, modelProcNode);
                    subFlow.setOwner(flow);
                }

                List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
                nodes.stream().filter(node -> node.getParentId().longValue() == modelProcNode.getId().longValue()).forEach(node -> {
                    AbstractAlgorithmNode subAlgorithmNode = createNode(nodeExecMap, subFlow, modelProcInstance, nodes, node, nodeConfigsMap, lines, toEndNode);
                    algorithmNodes.add(subAlgorithmNode);
                });

                createChainNode(subFlow, algorithmNodes, lines);
                if (subFlow instanceof SubPartFlow) {
                    try {
                        ((SubPartFlow)subFlow).setCurrentEndNode(toEndNode.getId());
                    } catch (NoEndChainNodeException e) {
                        throw new BusinessException("找不到结束节点");
                    }
                }
                flowRegisterListener(subFlow);
            } else {
                List<NodeConfig> configs = nodeConfigsMap.get(modelProcNode.getId());
                if (CollectionUtils.isEmpty(configs)) {
                    configs = Lists.newArrayList();
                }
                algorithmNode = doCreateNode(flow, modelProcNodeExec, modelProcNode, configs, modelProcInstance.getTenantId(), modelProcInstance.getModelProcDefId());
            }

            algorithmNode.setPreviousResult(JSON.parse(Optional.ofNullable(modelProcNodeExec.getInputData()).orElse("{}")));
            algorithmNode.setResult(JSON.parse(Optional.ofNullable(modelProcNodeExec.getOutputData()).orElse("{}")));
            algorithmNode.setStatus(AlgorithmNodeStatus.of(modelProcNodeExec.getStatus()));
            algorithmNode.setProps(JSON.parseObject(Optional.ofNullable(modelProcNodeExec.getProps()).orElse("{}")));
            return algorithmNode;
        } else {
            return createNode(flow, modelProcInstance, nodes, modelProcNode, nodeConfigsMap, lines, toEndNode);
        }
    }

    /**
     * 创建普通流程节点
     *
     * @param flow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @param nodeConfigs
     * @param tenantId
     * @param modelDefId
     * @return
     */
    private AbstractAlgorithmNode doCreateNode(Flow flow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode, List<NodeConfig> nodeConfigs, Long tenantId, Long modelDefId) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        Map<String, Object>  pathMap = Maps.newHashMap();
        pathMap.put(TENANT_ID, tenantId);
        pathMap.put(APP_ID, modelDefId);

        List<com.ikas.ai.framework.model.NodeConfig> configs = BeanUtils.convert(nodeConfigs, com.ikas.ai.framework.model.NodeConfig.class);
        configs.stream().forEach(nodeConfig -> {
            if (nodeConfig.getParamName().equals(MODEL_PATH_DIR)) {
                nodeConfig.setParamValue(CharacterReplaceUtils.resolvePlaceholders(nodeConfig.getParamValue(), pathMap));
            }
        });
        Map<String, com.ikas.ai.framework.model.NodeConfig> configMap = configs.stream().collect(Collectors.toMap(com.ikas.ai.framework.model.NodeConfig::getParamName, Function.identity()));

        AbstractAlgorithmNode target;
        switch (nodeType) {
            case READ_DATA:
                target = new ReadDataNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VARIABLE_SET:
                target = new VariableSetNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_PARTITION:
                target = new DataPartitionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FITTING_OF_POLYNOMIAL:
                target = new FittingOfPolynomialNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PREDICTOR_AND_SCORER:
                target = new PredictorAndScorerNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PARAM_WARN:
                target = new ParamWarnNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case WARN_VERIFY:
                target = new WarnVerifyNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LINEAR_REGRESSION:
                target = new LinearRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case NULL_HANDLE:
                target = new NullHandleNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MODEL_IMPORT:
                target = new ModelImportNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MODEL_STORE:
                target = new ModelStoreNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case NOISE_DATA_PROCESS:
                target = new NoiseDataProcessNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CORRELATION_COEFFICIENT_FEATURE_EXTRACTION:
                target = new CorrelationCoefficientFeatureExtractionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CLASSIFICATION_FORECAST:
                target = new ClassificationForecastNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case TABLE_PIVOT:
                target = new TablePivotNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case TIME_RESAMPLE:
                target = new TimeResampleNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_FILTER:
                target = new DataFilterNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_CONCAT:
                target = new DataConcatHandleNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_MERGE:
                target = new DataMergeHandleNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KAFKA_INPUT:
                target = new KafkaInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KAFKA_OUTPUT:
                target = new KafkaOutputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CORRELATION_COEFFICIENT_APPLY:
                target = new CorrelationCoefficientApplyNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STAMP_TO_DATETIME:
                target = new StampToDatetimeNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STR_TO_DATETIME:
                target = new StrToDatetimeNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PYTHON_EXTENSION_PROGRAM:
                target = new PythonExtensionProgramNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DORIS_INPUT:
                target = new DorisInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DORIS_OUTPUT:
                target = new DorisOutputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PCA:
                target = new PcaNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PCA_APPLY:
                target = new PcaApplyNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PLS:
                target = new PlsNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case ANOVA:
                target = new ANOVANode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case HOTELLING_T2:
                target = new HotellingT2Node(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SYNC_INPUT:
                target = new SyncInput(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SYNC_OUTPUT:
                target = new SyncOutput(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case GROUP_COLLECT:
                target = new GroupCollectNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MATH_STATISTICS:
                target = new MathStatisticsNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FORMULA_CALCULATE:
                target = new FormulaCalculateNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PREDICT:
                target = new PredictNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case AND_COMPOSITION_PREDICT:
                target = new AndCompositePredictNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case OR_COMPOSITION_PREDICT:
                target = new OrCompositePredictNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case COMPOSITION_PREDICT:
                target = new NormalCompositePredictNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case EXPERT_CONCLUSION:
                target = new ExpertConclusionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SUB_FLOW_INPUT:
                target = new SubFlowInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SUB_FLOW_OUTPUT:
                target = new SubFlowOutputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DISTRIBUTED_SPARK_SQL:
                target = new DistributedSparkSqlNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VERTICA_MERGE:
                target = new VerticalMergeNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_TYPE_CONVERT:
                target = new DataTypeConvertNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DISTRIBUTE_PMML:
                target = new DistributePmmlNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DISTRIBUTE_LOAD_PMML:
                target = new DistributeLoadPmmlNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CHI_SQUARED_TEST:
                target = new ChiSquareTestNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case BINARY_CLASSIFIER_EVALUATOR:
                target = new BinaryClassifierEvaluatorNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MULTI_CLASSIFIER_EVALUATOR:
                target = new MultiClassifierEvaluatorNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case REGRESSION_EVALUATION:
                target = new RegressionEvaluationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CLUSTER_EVALUATION:
                target = new ClusterEvaluationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KMEANS:
                target = new KMeansNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CATBOOST_BINARY_CLASSIFICATION:
                target = new CatboostBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CATBOOST_MULTICLASS_CLASSIFICATION:
                target = new CatboostMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case CATBOOST_REGRESSION:
                target = new CatboostRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KNN_BINARY_CLASSIFICATION:
                target = new KNNBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KNN_MULTICLASS_CLASSIFICATION:
                target = new KNNMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LIGHTGBM_REGRESSION:
                target = new LightgbmRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LIGHTGBM_BINARY_CLASSIFICATION:
                target = new LightgbmBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LIGHTGBM_MULTICLASS_CLASSIFICATION:
                target = new LightgbmMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LOGISTIC_REGRESSION_BINARY_CLASSIFICATION:
                target = new LogisticRegressionBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LOGISTIC_REGRESSION_MULTICLASS_CLASSIFICATION:
                target = new LogisticRegressionMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LSTM_BINARY_CLASSIFICATION:
                target = new LSTMBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LSTM_MULTICLASS_CLASSIFICATION:
                target = new LSTMMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LSTM_REGRESSION:
                target = new LSTMRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LSTM_TIME_SERIES:
                target = new LSTMTimeSeriesNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MLP_BINARY_CLASSIFICATION:
                target = new MLPBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MLP_MULTICLASS_CLASSIFICATION:
                target = new MLPMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MLP_REGRESSION:
                target = new MLPRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case NAIVE_BAYES_BINARY_CLASSIFICATION:
                target = new NativeBayesBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case NAIVE_BAYES_MULTICLASS_CLASSIFICATION:
                target = new NativeBayesMutilclassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SVM_BINARY_CLASSIFICATION:
                target = new SVMBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SVM_MULTICLASS_CLASSIFICATION:
                target = new SVMMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case XGBOOST_REGRESSION:
                target = new XgboostRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case XGBOOST_BINARY_CLASSIFICATION:
                target = new XgboostBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case XGBOOST_MULTICLASS_CLASSIFICATION:
                target = new XgboostMultiClassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DECISION_TREE_REGRESSION:
                target = new DecisionTreeRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DECISION_TREE_BINARY_CLASSIFICATION:
                target = new DecisionTreeBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DECISION_TREE_MULTICLASS_CLASSIFICATION:
                target = new DecisionTreeMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case RANDOM_FOREST_BINARY_CLASSIFICATION:
                target = new RandomForestBinaryClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case RANDOM_FOREST_MULTICLASS_CLASSIFICATION:
                target = new RandomForestMulticlassClassificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case RANDOM_FOREST_REGRESSION:
                target = new RandomForestRegressionNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case ISOLATION_FOREST:
                target = new IsolationForestNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case T_TEST:
                target = new TTestNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case KS_TEST:
                target = new KSTestNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_SOURCE_INPUT:
                target = new DataSourceInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_SOURCE_OUTPUT:
                target = new DataSourceOutputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_VIEW_INPUT:
                target = new DataViewInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case HORIZONTAL_MERGE:
                target = new HorizontalMergeNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STATE_MATRIX:
                target = new StateMatrixNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VBM_PREDICT:
                target = new VbmPredictNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VBM_WARNING:
                target = new VbmWarningNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DEFINITE_INTEGRAL:
                target = new DefiniteIntegralNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FORMULA_CALCULATE_MULTI:
                target = new FormulaCalculateMultiNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FLOW_PARAM:
                target = new FlowParamNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DEAD_POINT_WARNING_ZHJP:
                target = new DeadPointWarningZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case RESIDUAL_ALERT_ZHJP:
                target = new ResidualAlertZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STEP_ALERT_ZHJP:
                target = new StepAlertZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case LONG_PERIOD_WARNING_ZHJP:
                target = new LongPeriodWarningZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case ACTUAL_VALUE_ALERT:
                target = new ActualValueAlertNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MULTIPLE_SELECTION_WARNING:
                target = new MultipleSelectionWarningNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case SLIDING_WINDOW:
                target = new SlidingWindowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case HOTSPOT_ZHJP:
                target = new HotspotZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case COLDSPOT_ZHJP:
                target = new ColdspotZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case TIMER:
                target = new TimerNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_CLEANING_ZHJP:
                target = new DataCleaningZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case COLUMN_SELECT:
                target = new ColumnSelectNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VBM_PREDICTION_ZHJP:
                target = new VBMPredictionZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case ACTUAL_VALUE_ALERT_ZHJP:
                target = new ActualValueAlertZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STABLE_CONDITION_RECOGNITION_AND_SAMPLE_SLICING:
                target = new StableConditionRecognitionAndSampleSlicingNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case COLUMN_RENAME:
                target = new ColumnRenameNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case COMPOSITION_ALERT:
                target = new CompositionAlertNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case TIME_SERIES_DATA_SOURCE_OUT:
                target = new TimeSeriesDataSourceOutputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_ROUTE:
                target = new DataRouteAlgorithmNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STABLE_CONDITION_IDENTIFICATION:
                target = new StableConditionIdentificationNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case MISSING_VALUE_HANDLER:
                target = new MissingValueHandlerNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case VOLATILITY_ALERT:
                target = new VolatilityAlertZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case DATA_SORT:
                target = new DataSortNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case METE_DATA_INPUT:
                target = new MeteInputNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FAULT_DIAGNOSIS_ZHJP:
                target = new FaultDiagNosisZHJPNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case STATUS_CHANGE_RECOGNIZE:
                target = new StatusChangeRecognizeNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FOR_CYCLE_START:
                target = new ForCycleFlowStartNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case FOR_CYCLE_END:
                target = new ForCycleFlowEndNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case WHILE_CYCLE_START:
                target = new WhileCycleFlowStartNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case WHILE_CYCLE_END:
                target = new WhileCycleFlowEndNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case GROUP_CYCLE_START:
                target = new GroupCycleFlowStartNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case GROUP_CYCLE_END:
                target = new GroupCycleFlowEndNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PARTITION_CYCLE_START:
                target = new PartitionCycleFlowStartNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            case PARTITION_CYCLE_END:
                target = new PartitionCycleFlowEndNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, configMap);
                break;
            default:
                throw new BusinessException(String.format("算子节点(%s)还未实现", nodeType.getNodeName()));
        }
        target.setPropExpressions(modelProcNode.getPropExpressions());
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }

    /**
     * 创建子流程节点
     *
     * @param flow
     * @param subFlow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @return
     */
    private AbstractAlgorithmNode doCreateSubFlowNode(Flow flow, SubFlow subFlow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        AbstractAlgorithmNode target = new SubFlowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, subFlow, subFlowEventLoop);
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }


    /**
     * 创建for循环子流程节点
     *
     * @param flow
     * @param subFlow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @return
     */
    private AbstractAlgorithmNode doCreateForCycleSubFlowNode(Flow flow, SubFlow subFlow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        AbstractAlgorithmNode target = new ForCycleFlowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, subFlow, subFlowEventLoop);
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }

    /**
     * 创建while循环子流程节点
     *
     * @param flow
     * @param subFlow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @return
     */
    private AbstractAlgorithmNode doCreateWhileCycleSubFlowNode(Flow flow, SubFlow subFlow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        AbstractAlgorithmNode target = new WhileCycleFlowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, subFlow, subFlowEventLoop);
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }


    /**
     * 创建分组循环子流程节点
     *
     * @param flow
     * @param subFlow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @return
     */
    private AbstractAlgorithmNode doCreateGroupCycleSubFlowNode(Flow flow, SubFlow subFlow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        AbstractAlgorithmNode target = new GroupCycleFlowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, subFlow, subFlowEventLoop);
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }

    /**
     * 创建分块循环子流程节点
     *
     * @param flow
     * @param subFlow
     * @param modelProcNodeExec
     * @param modelProcNode
     * @return
     */
    private AbstractAlgorithmNode doCreatePartitionCycleSubFlowNode(Flow flow, SubFlow subFlow, ModelProcNodeExec modelProcNodeExec, ModelProcNode modelProcNode) {
        String nodeTypeName = modelProcNode.getModelProcNodeTypeName();
        NodeType nodeType = NodeType.of(nodeTypeName);
        if (Objects.isNull(nodeType)) {
            throw new BusinessException(String.format("节点创建失败，noteTypeName = %s不存在", nodeTypeName));
        }

        AbstractAlgorithmNode target = new PartitionCycleFlowNode(modelProcNode.getName(), modelProcNode.getId(), modelProcNodeExec.getId(), remoteHost, flow, subFlow, subFlowEventLoop);
        target.setCache(modelProcNode.getCache());
        target.checkCache();
        nodeRegisterListener(target);
        return target;
    }

    /**
     * 构建chinNode
     *
     * @param flow
     * @param algorithmNodes
     * @param lines
     * @return
     */
    private Map<Long, ChainNode> createChainNode(Flow flow, List<AbstractAlgorithmNode> algorithmNodes, List<ModelProcNodeLine> lines) {
        Map<Long, ChainNode> chainNodeMap = Maps.newHashMap();
        algorithmNodes.stream().forEach(node -> {
            ChainNode chainNode = new ChainNode(node);
            chainNodeMap.put(node.nodeId(), chainNode);
        });

        List<ChainNode> startNodes = Lists.newArrayList();
        List<ChainNode> endNodes = Lists.newArrayList();
        // 连线串起来(包含主流程和子流程)
        lines.stream().forEach(line -> {
            ChainNode fromNode = chainNodeMap.get(line.getFromNode());
            ChainNode toNode = chainNodeMap.get(line.getToNode());

            if (Objects.nonNull(fromNode) && Objects.nonNull(toNode)) {
                NodeLine nodeLine = createNodeLine(line);
                if (Objects.nonNull(nodeLine)) {
                    fromNode.appendNext(toNode, nodeLine);
                } else {
                    fromNode.appendNext(toNode);
                }
                toNode.appendPrevious(fromNode);
            }
        });
        chainNodeMap.values().forEach(chainNode -> {
            // 没有上一层节点，说明是起点
            if (chainNode.getPrevious().size() == 0) {
                startNodes.add(chainNode);
            } else if (chainNode.getNext().size() == 0) {
                endNodes.add(chainNode);
            }
        });
        flow.setStartNodes(startNodes);
        flow.setEndNodes(endNodes);

        flow.setChainNodeMap(chainNodeMap);
        return chainNodeMap;
    }

    private NodeLine createNodeLine(ModelProcNodeLine modelProcNodeLine) {
        if (StringUtils.isEmpty(modelProcNodeLine.getInMark()) && StringUtils.isEmpty(modelProcNodeLine.getOutMark()) && StringUtils.isEmpty(modelProcNodeLine.getMark()))  {
            return null;
        }
        FlowDirection  in = null, out = null, lineType = null;
        Object attachValue = null;
        if (StringUtils.isNotEmpty(modelProcNodeLine.getInMark())) {
            in = FlowDirection.of(modelProcNodeLine.getInMark());
        }
        if (StringUtils.isNotEmpty(modelProcNodeLine.getOutMark())) {
            out = FlowDirection.of(modelProcNodeLine.getOutMark());
        }
        if (StringUtils.isNotEmpty(modelProcNodeLine.getMark())) {
            lineType = FlowDirection.of(modelProcNodeLine.getMark());
        }
        if (StringUtils.isNotEmpty(modelProcNodeLine.getAttachValue())) {
            attachValue = modelProcNodeLine.getAttachValue();
        }
        return NodeLine.builder().in(in).out(out).lineType(lineType).attachValue(attachValue).build();
    }

    /**
     * 启动流程
     */
    @Transactional
    public long startPublishFlow(long publishModelProcId, PublishProcDTO publishProc) {
        // 参数解析
        Map<String, Object> flowParams = publishProc.getFlowParams();
        Map<Long, List<NodeConfig>> replaceNodeConfigs = publishProc.getReplaceNodeConfigs();
        Long userId = publishProc.getUserId();
        String jsonConfig = publishProc.getJsonConfig();
        JSONObject config = null;
        if( StringUtils.isNotBlank(jsonConfig)){
            config = JSONObject.parseObject(jsonConfig);
        }
        CalculateType calcType = CalculateType.of(publishProc.getCalcType());

        PublishModelProc publishModelProc = publishModelProcService.getById(publishModelProcId);
        if (Objects.isNull(publishModelProc)) {
            throw new BusinessException(String.format("发布流程不存在，id=%d", publishModelProcId));
        }
        // 节点
        List<ModelProcNode> nodes = StringUtils.isNotEmpty(publishModelProc.getNodes()) ? JSON.parseArray(publishModelProc.getNodes(), ModelProcNode.class) : Lists.newArrayList();
        // 节点配置
        List<NodeConfig> nodeConfigs = StringUtils.isNotEmpty(publishModelProc.getConfigs()) ? JSON.parseArray(publishModelProc.getConfigs(), NodeConfig.class) : Lists.newArrayList();
        // 节点连线
        List<ModelProcNodeLine> lines = StringUtils.isNotEmpty(publishModelProc.getLines()) ? JSON.parseArray(publishModelProc.getLines(), ModelProcNodeLine.class) : Lists.newArrayList();

        ModelProcInstance modelProcInstance = createPublishFlow(userId, publishModelProc, nodes, nodeConfigs, lines, replaceNodeConfigs, config, publishProc.getMode(), flowParams, calcType);
        // 保存最新的流程实例id
        publishModelProc.setCurrentProcInstanceId(modelProcInstance.getId());
        publishModelProcService.updateById(publishModelProc);
        RedisUtil.Hash.put(PUBLISH_PROC_KEY + group, modelProcInstance.getId().toString(), flowFinishPushMqListener.createFaultInfo(modelProcInstance, publishModelProc));
        log.info("应用{}-{}发布成功", publishModelProc.getName(), modelProcInstance.getId());
        return modelProcInstance.getId();
    }

    /**
     * 构建发布流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createPublishFlow(long userId, PublishModelProc publishModelProc, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines, Map<Long, List<NodeConfig>> replaceNodeConfigs, JSONObject config, String mode, Map<String, Object> globalProperties, CalculateType calcType) {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
        // 替换原来配置
        nodeConfigsMap.putAll(replaceNodeConfigs);

        FlowType flowType;
        if (publishModelProc.getType().byteValue() == PublishAppType.FLOW.getType().byteValue()) {
            flowType = FlowType.INFERENCE;
        } else if (publishModelProc.getType().byteValue() == PublishAppType.BATCH.getType().byteValue()) {
            flowType = FlowType.BATCH_FULL_FLOW;
        } else {
            flowType = FlowType.SYNC_FULL_FLOW;
        }

        // 流程实例 ModelProcInstance
        ModelProcInstance modelProcInstance = modelProcInstanceService.insert(publishModelProc, flowType, userId);
        Flow flow;
        if (publishModelProc.getType().byteValue() == PublishAppType.FLOW.getType().byteValue()) {
            flow = new InferenceFlow(publishModelProc.getProjectId(), publishModelProc.getName(), publishModelProc.getModelProcDefId(), modelProcInstance.getId(), publishModelProc.getTenantId(), remoteHost, config, mode, publishModelProc.getId(), globalProperties, calcType);
        } else if (publishModelProc.getType().byteValue() == PublishAppType.BATCH.getType().byteValue()) {
            flow = new BatchFullFlow(publishModelProc.getProjectId(), publishModelProc.getName(), publishModelProc.getModelProcDefId(), modelProcInstance.getId(), publishModelProc.getTenantId(), remoteHost, config, mode, publishModelProc.getId(), globalProperties, calcType);
        } else {
            flow = new SyncFullFlow(publishModelProc.getProjectId(), publishModelProc.getName(), publishModelProc.getModelProcDefId(), modelProcInstance.getId(), publishModelProc.getTenantId(), remoteHost, config, mode, publishModelProc.getId(), globalProperties, calcType);
        }

        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNodeForPublish(flow, modelProcInstance, publishModelProc, nodes, node, nodeConfigsMap, lines);
            algorithmNodes.add(algorithmNode);
        });

        createChainNode(flow, algorithmNodes, lines);
        publishFlowRegisterListener(flow);
        publishFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }

    /**
     * 构建从缓存执行的流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createPartFromCachedFlow(long userId, ModelProcDef modelProcDef, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines) throws NoEndChainNodeException {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));

        // 流程实例 ModelProcInstance
        ModelProcInstance modelProcInstance = modelProcInstanceService.insert(modelProcDef, FlowType.PART_FROM_CACHED, userId);
        JSONObject flowResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
        Map<String, Object> globalProperties = modelProcParamsService.getParams(modelProcDef.getId());
        CalculateType calcType = CalculateType.of(modelProcDef.getCalcType());
        PartFromCachedFlow flow = new PartFromCachedFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, calcType);

        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNode(flow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
            algorithmNodes.add(algorithmNode);
        });

        createChainNode(flow, algorithmNodes, lines);
        updateModelProcInstance(flow, modelProcInstance);
        flowRegisterListener(flow);
        normalFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }

    /**
     * 构建从缓存执行流程
     *
     * @param nodes
     * @param nodeConfigs
     * @param lines
     * @return
     */
    private ModelProcInstance createPartFromCachedFlow(List<ModelProcNodeExec> execs, ModelProcDef modelProcDef, List<ModelProcNode> nodes, List<NodeConfig> nodeConfigs, List<ModelProcNodeLine> lines) throws NoEndChainNodeException {
        Map<Long, List<NodeConfig>> nodeConfigsMap = nodeConfigs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
        Map<Long, ModelProcNodeExec> nodeExecMap = execs.stream().collect(Collectors.toMap(ModelProcNodeExec::getModelProcNodeId, Function.identity()));

        // 流程实例 ModelProcInstance
        ModelProcInstance modelProcInstance = modelProcInstanceService.getCurrentModelProcInstance(modelProcDef.getId());
        JSONObject flowResource = sysTenantResourceService.getSysTenantResourceByProcDef(modelProcDef);
        Map<String, Object> globalProperties = modelProcParamsService.getParams(modelProcDef.getId());
        CalculateType calcType = CalculateType.of(modelProcDef.getCalcType());

        PartFromCachedFlow flow = new PartFromCachedFlow(modelProcDef.getModelProjectId(), modelProcDef.getName(), modelProcDef.getId(), modelProcInstance.getId(), modelProcDef.getTenantId(), remoteHost, flowResource, modelProcDef.getMode(), globalProperties, calcType);
        List<AbstractAlgorithmNode> algorithmNodes = Lists.newArrayList();
        nodes.stream().filter(node -> node.isRootNode()).forEach(node -> {
            AbstractAlgorithmNode algorithmNode = createNode(nodeExecMap, flow, modelProcInstance, nodes, node, nodeConfigsMap, lines);
            algorithmNodes.add(algorithmNode);
        });

        createChainNode(flow, algorithmNodes, lines);
        modelProcInstance.setFlowType(FlowType.PART_FROM_CACHED.name());
        updateModelProcInstance(flow, modelProcInstance);
        flowRegisterListener(flow);
        normalFlowEventLoop.addFlow(flow);
        return modelProcInstance;
    }
}
