package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.ikas.ai.common.model.BinaryTuple;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.vo.SysTenantResourceConfigVO;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.BeanUtils;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.framework.enums.CalculateType;
import com.ikas.ai.framework.enums.NodeType;
import com.ikas.ai.server.common.enums.NodeTypeEnum;
import com.ikas.ai.server.common.parser.AiModelParser;
import com.ikas.ai.server.common.parser.model.AiModelMetaData;
import com.ikas.ai.server.common.parser.model.NodeConfigMetaData;
import com.ikas.ai.server.common.parser.model.NodeLineMetaData;
import com.ikas.ai.server.common.parser.model.NodeMetaData;
import com.ikas.ai.server.module.data.service.ClickHouseService;
import com.ikas.ai.server.module.filesystem.dto.ModelFileUse;
import com.ikas.ai.server.module.filesystem.service.ModelFileUseService;
import com.ikas.ai.server.module.flow.dao.*;
import com.ikas.ai.server.module.flow.dto.*;
import com.ikas.ai.server.module.flow.enums.ModelRunModeEnum;
import com.ikas.ai.server.module.flow.enums.PublishAppType;
import com.ikas.ai.server.module.flow.model.*;
import com.ikas.ai.server.module.model.model.ModelApp;
import com.ikas.ai.server.module.model.model.dto.LightResourceDTO;
import com.ikas.ai.server.module.model.service.ModelAppParamsService;
import com.ikas.ai.server.module.model.service.ModelAppService;
import com.ikas.ai.server.module.model.service.SysTenantResourceService;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import com.ikas.ai.server.module.project.service.ModelProjectService;
import com.ikas.ai.utils.CharacterReplaceUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

/**
 * @Description: 流程service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:15
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcDefService extends ServiceImpl<ModelProcDefDao, ModelProcDef> {

    private static final String MODEL_PATH = "model_path";
    private static final String MODEL_FILENAME_PREFIX = "model_filename_prefix";
    private static final String MODEL_ID = "model_id";
    private static final String NODE_TYPE = "nodeType";
    private static final String CONTENT = "content";
    private static final String PARAMS = "params";
    private static final String TABLE_NAME = "table_name";
    private static final String TYPE = "type";
    private static final String DATA_SOURCE_ID = "data_source_id";
    private static final String DATA_VIEW_ID = "data_view_id";

    @Resource
    private ModelProcNodeService modelProcNodeService;

    @Resource
    private ModelProcNodeTypeService modelProcNodeTypeService;

    @Resource
    private NodeConfigTemplateService nodeConfigTemplateService;

    @Resource
    private ModelProcNodeExecService modelProcNodeExecService;

    @Resource
    private NodeConfigService nodeConfigService;

    @Autowired
    private ModelProcNodeLineService modelProcNodeLineService;

    @Resource
    private ModelProcDefDao modelProcDefDao;

    @Resource
    private ModelProcNodeDao modelProcNodeDao;

    @Resource
    private NodeConfigDao nodeConfigDao;

    @Resource
    private ModelProcNodeLineDao modelProcNodeLineDao;

    @Resource
    private ModelProcInstanceDao modelProcInstanceDao;

    @Resource
    private ModelProcNodeExecDao modelProcNodeExecDao;

    @Resource
    private FlowService flowService;

    @Resource
    @Lazy
    private PublishModelProcService publishModelProcService;
    @Resource
    private ModelProjectService modelProjectService;
    @Resource
    private ModelFileUseService modelFileUseService;
    @Resource
    @Lazy
    private ModelAppService modelAppService;
    @Resource
    private ModelProcParamsService modelProcParamsService;
    @Resource
    private ClickHouseService clickHouseService;
    @Resource
    private ModelTableReferenceService modelTableReferenceService;
    @Resource
    private SysTenantResourceService sysTenantResourceService;
    @Resource
    private ModelProcDefVersionService modelProcDefVersionService;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private ModelAppParamsService modelAppParamsService;

    @Value("${proc.async.delete.topic}")
    private String topic;

    @Value("${proc.async.delete.exec.topic}")
    private String execTopic;

    /**
     * 根据工程id 获取流程列表
     *
     * @param projectId
     * @return
     */
    public List<ModelProcDefSimplyDTO> getProcDefForSimplyInfo(long projectId) {
        List<ModelProcDef> list = baseMapper.listForSimplyInfo(projectId);
        return BeanUtils.convert(list, ModelProcDefSimplyDTO.class);
    }

    /**
     * 保存流程
     *
     * @param modelProcDefAddDTO
     * @param user
     */
    @Transactional(rollbackFor = Exception.class)
    public ModelProcDef saveModelProcDef(ModelProcDefAddDTO modelProcDefAddDTO, SysUser user) {
        ModelProcDef modelProcDef = BeanUtils.copy(modelProcDefAddDTO, ModelProcDef.class);
        if (Objects.isNull(modelProcDef.getId())) {
            modelProcDef.setCreateTime(new Date());
            modelProcDef.setCreator(user.getUserName());
            modelProcDef.setTenantId(user.getTenantId());
            modelProcDef.setMode(getDefaultMode());
        } else {
            boolean isExecuting = flowService.isExecutingForProcDef(modelProcDef.getId());
            if (isExecuting) {
                throw new BusinessException("流程正在运行，不允许修改");
            }
            modelProcDef.setUpdateTime(new Date());
            //删除连线
            modelProcNodeLineDao.deleteByDefId(modelProcDef.getId());
        }
        saveOrUpdate(modelProcDef);
        modelProcDef = getById(modelProcDef.getId());

        String content = CharacterReplaceUtils.replaceCompareCharacter(modelProcDef.getContent());
        AiModelMetaData aiModelMetaData = AiModelParser.parse(content);
        Set<Long> subFlowIds = Sets.newHashSet();
        Map<String, ModelProcNode> nodeMap = saveMetaData(modelProcDef, aiModelMetaData, null, subFlowIds);
        modelProcNodeService.removeProcSubNodesExclude(modelProcDef, subFlowIds);
        updateConfig(modelProcDef, aiModelMetaData);
        List<NodeConfig> nodeConfigList = parseNodeConfigMetaData(modelProcDef, nodeMap, aiModelMetaData.getConfigsMap());
        saveModelFileUse(modelProcDef, nodeMap, nodeConfigList);
        saveDatasetTables(modelProcDef, nodeMap, nodeConfigList);
        updateModelProcChange(modelProcDef, nodeMap);
        return modelProcDef;
    }

    public String getDefaultMode() {
        JSONArray supportModes;
        try {
            LightResourceDTO lightResourceDto = modelAppService.getResidentResource();
            supportModes = lightResourceDto.getSupportModes();
        } catch (Exception exception) {
            log.error("getResidentResource error", exception);
            supportModes = new JSONArray(Lists.newArrayList(ModelRunModeEnum.LIGHT.getMode()));
        }
        if (supportModes.contains(ModelRunModeEnum.LIGHT.getMode())) {
            return ModelRunModeEnum.LIGHT.getMode();
        } else {
            return ModelRunModeEnum.CLUSTER.getMode();
        }
    }

    /**
     * 保存画布元数据
     *
     * @param modelProcDef
     * @param aiModelMetaData
     * @param parentModelProcNode
     */
    private Map<String, ModelProcNode> saveMetaData(ModelProcDef modelProcDef, AiModelMetaData aiModelMetaData, ModelProcNode parentModelProcNode, Set<Long> subFlowIds) {
        Map<String, NodeMetaData> nodeMetaDataMap = aiModelMetaData.getNodesMap();
        Map<String, ModelProcNode> nodeMap = saveNode(modelProcDef, nodeMetaDataMap, parentModelProcNode, subFlowIds);
        Map<String, List<NodeConfigMetaData>> nodeConfigMetaDataMap = aiModelMetaData.getConfigsMap();
        saveConfig(modelProcDef, nodeMap, nodeConfigMetaDataMap, subFlowIds);
        List<NodeLineMetaData> nodeLineMetaDataList = aiModelMetaData.getLineData();
        saveLine(modelProcDef, nodeMap, nodeLineMetaDataList, nodeMetaDataMap);
        return nodeMap;
    }

    /**
     * 更新配置，替换流程参数
     *
     * @param modelProcDef
     * @param aiModelMetaData
     */
    private void updateConfig(ModelProcDef modelProcDef, AiModelMetaData aiModelMetaData) {
        Map<String, NodeConfig> oldConfigsMap = nodeConfigService.listByDefId(modelProcDef.getId()).stream().collect(Collectors.toMap(cfg -> {
            return StringUtils.join(new String[]{String.valueOf(cfg.getModelProcNodeId()), String.valueOf(cfg.getParamIndex())}, "_");
        }, Function.identity()));

        Map<String, NodeMetaData> nodesMap = aiModelMetaData.getNodesMap();
        Map<String, List<NodeConfigMetaData>> configsMap = aiModelMetaData.getConfigsMap();
        Map<String, Long> instance2NodeIdMap = modelProcNodeService.queryNodesByProcDefId(modelProcDef.getId()).stream().collect(Collectors.toMap(ModelProcNode::getInstanceId, ModelProcNode::getId));
        Map<String, NodeConfigMetaData> newConfigsMap = Maps.newHashMap();
        for (Map.Entry<String, List<NodeConfigMetaData>> entry : configsMap.entrySet()) {
            NodeMetaData nodeMetaData = nodesMap.get(entry.getKey());
            // 子流程
            if (nodeMetaData.getModelProcNodeTypeName().equals(NodeType.SUB_FLOW.getCode())
                    || nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.FOR_CYCLE.getCode())
                    || nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.WHILE_CYCLE.getCode())
                    || nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.GROUP_CYCLE.getCode())
                    || nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.PARTITION_CYCLE.getCode())) {
                NodeConfigMetaData nodeConfigMetaData = entry.getValue().get(0);
                AiModelMetaData subAiModelMetaData = AiModelParser.parse(nodeConfigMetaData.getParamValue());
                updateConfig(modelProcDef, subAiModelMetaData);
            } else {
                Long nodeId = instance2NodeIdMap.get(entry.getKey());
                for (NodeConfigMetaData nodeConfigMetaData : entry.getValue()) {
                    newConfigsMap.put(StringUtils.join(new String[]{String.valueOf(nodeId), String.valueOf(nodeConfigMetaData.getParamIndex())}, "_"), nodeConfigMetaData);
                }
            }
        }
        List<NodeConfig> updates = Lists.newArrayList();
        oldConfigsMap.entrySet().forEach(entry -> {
            NodeConfig nodeConfig = entry.getValue();
            NodeConfigMetaData nodeConfigMetaData = newConfigsMap.get(entry.getKey());
            if (Objects.nonNull(nodeConfigMetaData)) {
                if (!Objects.equals(nodeConfig.getParamValue(), nodeConfigMetaData.getParamValue())) {
                    nodeConfig.setParamValue(nodeConfigMetaData.getParamValue());
                    updates.add(nodeConfig);
                }
            }
        });
        if (!CollectionUtils.isEmpty(updates)) {
            nodeConfigService.updateBatchById(updates);
        }
    }

    private List<NodeConfig> parseNodeConfigMetaData(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap, Map<String, List<NodeConfigMetaData>> nodeConfigMetaDataMap) {
        List<NodeConfig> nodeConfigList = Lists.newArrayList();
        nodeConfigMetaDataMap.forEach((id, list) -> {
            ModelProcNode modelProcNode = nodeMap.get(id);
            if (Objects.isNull(modelProcNode)) {
                throw new BusinessException("配置关联的算法节点不存在");
            }
            for (NodeConfigMetaData nodeConfigMetaData : list) {
                NodeConfig nodeConfig = new NodeConfig();
                nodeConfig.setModelProcDefId(modelProcDef.getId());
                nodeConfig.setParamIndex(nodeConfigMetaData.getParamIndex());
                nodeConfig.setParamName(nodeConfigMetaData.getParamName());
                nodeConfig.setParamValue(nodeConfigMetaData.getParamValue());
                nodeConfig.setModelProcNodeId(modelProcNode.getId());
                nodeConfigList.add(nodeConfig);
            }
        });
        return nodeConfigList;
    }

    private void saveModelFileUse(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap, List<NodeConfig> nodeConfigList) {
        //删除模型使用文件
        modelFileUseService.deleteByDefId(modelProcDef.getId());
        List<ModelProcNode> modelProcNodeList = nodeMap.values().stream().filter(p -> NodeType.MODEL_IMPORT.getCode().equalsIgnoreCase(p.getModelProcNodeTypeName())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(modelProcNodeList)) {
            return;
        }
        modelProcNodeList.forEach(modelProcNode -> {
            List<NodeConfig> nodeConfigListList = nodeConfigList.stream().filter(p -> Objects.equals(p.getModelProcNodeId(), modelProcNode.getId())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(nodeConfigListList)) {
                return;
            }
            NodeConfig modelIdNodeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equalsIgnoreCase(MODEL_ID)).findFirst().orElse(null);
            if (null == modelIdNodeConfig) {
                return;
            }
            modelFileUseService.save(buildModelFileUse(modelProcDef, modelProcNode, nodeConfigListList, modelIdNodeConfig));
        });
    }

    /**
     * 更新流程使用到的数据集
     *
     * @param modelProcDef
     * @param nodeMap
     * @param nodeConfigList
     */
    private void saveDatasetTables(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap, List<NodeConfig> nodeConfigList) {
        boolean update = false;
        // 过滤静态数据输入组件
        List<ModelProcNode> dataSetProcNodeList = nodeMap.values().stream().filter(p -> NodeType.READ_DATA.getCode().equalsIgnoreCase(p.getModelProcNodeTypeName())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(dataSetProcNodeList)) {
            Map<Integer, Set<String>> tableMap = Maps.newHashMap();
            dataSetProcNodeList.forEach(modelProcNode -> {
                List<NodeConfig> nodeConfigListList = nodeConfigList.stream().filter(p -> Objects.equals(p.getModelProcNodeId(), modelProcNode.getId())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(nodeConfigListList)) {
                    return;
                }
                NodeConfig tableNameConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equalsIgnoreCase(TABLE_NAME)).findFirst().orElse(null);
                NodeConfig tableTypeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equalsIgnoreCase(TYPE)).findFirst().orElse(null);
                if (Objects.isNull(tableNameConfig) ||
                        StringUtils.isEmpty(tableNameConfig.getParamValue()) ||
                        Objects.isNull(tableTypeConfig) ||
                        StringUtils.isEmpty(tableTypeConfig.getParamValue())) {
                    return;
                }
                Integer key = Integer.parseInt(tableTypeConfig.getParamValue());
                Set<String> set = tableMap.get(key);
                if (CollectionUtils.isEmpty(set)) {
                    set = Sets.newHashSet();
                    tableMap.put(key, set);
                }
                set.add(tableNameConfig.getParamValue());
            });
            modelTableReferenceService.saveTableReferenceByModelDef(modelProcDef, tableMap);
        } else {
            modelTableReferenceService.deleteReferenceByModelProc(modelProcDef.getId());
        }

        // 过滤数据库输入和输出组件
        List<ModelProcNode> dataSourceProcNodeList = nodeMap.values().stream().filter(p ->
                NodeType.DATA_SOURCE_INPUT.getCode().equalsIgnoreCase(p.getModelProcNodeTypeName()) ||
                        NodeType.DATA_SOURCE_OUTPUT.getCode().equalsIgnoreCase(p.getModelProcNodeTypeName())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(dataSourceProcNodeList)) {
            Set<String> datasourceIds = Sets.newHashSet();
            dataSourceProcNodeList.forEach(modelProcNode -> {
                List<NodeConfig> nodeConfigListList = nodeConfigList.stream().filter(p -> Objects.equals(p.getModelProcNodeId(), modelProcNode.getId())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(nodeConfigListList)) {
                    return;
                }
                NodeConfig nodeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equalsIgnoreCase(DATA_SOURCE_ID)).findFirst().orElse(null);
                if (null == nodeConfig || StringUtils.isEmpty(nodeConfig.getParamValue())) {
                    return;
                }
                datasourceIds.add(nodeConfig.getParamValue());
            });
            update = true;
            modelProcDef.setDataSourceIds(datasourceIds);
        }

        //过滤数据视图组件
        List<ModelProcNode> dataViewProcNodeList = nodeMap.values().stream().filter(p -> NodeType.DATA_VIEW_INPUT.getCode().equalsIgnoreCase(p.getModelProcNodeTypeName())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(dataViewProcNodeList)) {
            Set<String> dataViewIds = Sets.newHashSet();
            dataViewProcNodeList.forEach(modelProcNode -> {
                List<NodeConfig> nodeConfigListList = nodeConfigList.stream().filter(p -> Objects.equals(p.getModelProcNodeId(), modelProcNode.getId())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(nodeConfigListList)) {
                    return;
                }
                NodeConfig nodeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equalsIgnoreCase(DATA_VIEW_ID)).findFirst().orElse(null);
                if (null == nodeConfig || StringUtils.isEmpty(nodeConfig.getParamValue())) {
                    return;
                }
                dataViewIds.add(nodeConfig.getParamValue());
            });
            update = true;
            modelProcDef.setDataViewIds(dataViewIds);
        }
        if (update) {
            updateById(modelProcDef);
        }
    }

    private void updateModelProcChange(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap) {
        for (ModelProcNode modelProcNode : nodeMap.values()) {
            if (modelProcNode.isAdd()) {
                modelProcDef.setChange(true);
                updateById(modelProcDef);
                break;
            }
        }
    }

    private ModelFileUse buildModelFileUse(ModelProcDef modelProcDef, ModelProcNode modelProcNode, List<NodeConfig> nodeConfigListList, NodeConfig modelIdNodeConfig) {
        ModelFileUse modelFileUse = new ModelFileUse();
        modelFileUse.setModelId(Long.valueOf(modelIdNodeConfig.getParamValue()));
        modelFileUse.setModelProjectId(modelProcDef.getModelProjectId());
        modelFileUse.setModelProcInstanceId(modelProcDef.getCurrentProcInstanceId());
        modelFileUse.setModelProcNodeId(modelProcNode.getId());
        modelFileUse.setModelProcDefId(modelProcDef.getId());
        NodeConfig modelPathNodeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equals(MODEL_PATH)).findFirst().orElse(null);
        NodeConfig modelNameNodeConfig = nodeConfigListList.stream().filter(p -> p.getParamName().equals(MODEL_FILENAME_PREFIX)).findFirst().orElse(null);
        if (null != modelPathNodeConfig && null != modelNameNodeConfig) {
            modelFileUse.setFileName(modelNameNodeConfig.getParamValue());
            modelFileUse.setFilePath(modelPathNodeConfig.getParamValue());
        }
        modelFileUse.setCreateTime(new Date());
        modelFileUse.setUpdateTime(new Date());
        return modelFileUse;
    }

    /**
     * 保存算法节点
     *
     * @param nodeMetaDataMap
     */
    private Map<String, ModelProcNode> saveNode(ModelProcDef modelProcDef, Map<String, NodeMetaData> nodeMetaDataMap, ModelProcNode parentModelProcNode, Set<Long> subFlowIds) {
        Map<String, ModelProcNode> nodeMap = Maps.newHashMap();

        List<ModelProcNode> nodes = Lists.newArrayList();
        List<String> reserve = Lists.newArrayList();
        nodeMetaDataMap.forEach((id, nodeMetaData) -> {
            if (nodeMetaData.getNodeStatus() == AlgorithmNodeStatus.NOT_CONFIG.getStatus() ||
                    nodeMetaData.getNodeStatus() == AlgorithmNodeStatus.RESET.getStatus() ||
                    nodeMetaData.getNodeStatus() == AlgorithmNodeStatus.CONFIGED.getStatus() ||
                    nodeMetaData.getNodeStatus() == AlgorithmNodeStatus.UPDATED.getStatus()) {
                ModelProcNode modelProcNode = new ModelProcNode();
                modelProcNode.setModelProcDefId(modelProcDef.getId());
                modelProcNode.setModelProcNodeTypeId(nodeMetaData.getModelProcNodeTypeId());
                modelProcNode.setModelProcNodeTypeName(nodeMetaData.getModelProcNodeTypeName());
                modelProcNode.setName(nodeMetaData.getName());
                modelProcNode.setDescription(nodeMetaData.getDescription());
                modelProcNode.setInstanceId(id);
                modelProcNode.setPropExpressions(CollectionUtils.isEmpty(nodeMetaData.getPropExpressions()) ? null : nodeMetaData.getPropExpressions());
                // 暂时当做叶子节点处理
                modelProcNode.setLeaf(true);
                // 静态数据输入、kafka输出、子流程不支持缓存
                if (nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.READ_DATA.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.KAFKA_OUTPUT.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.SUB_FLOW.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.FOR_CYCLE.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.WHILE_CYCLE.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.GROUP_CYCLE.getCode()) ||
                        nodeMetaData.getModelProcNodeTypeName().equals(NodeTypeEnum.PARTITION_CYCLE.getCode())) {
                    modelProcNode.setCache((byte) -1);
                } else {
                    modelProcNode.setCache(nodeMetaData.getCache());
                }
                modelProcNode.setAdd(true);
                if (Objects.nonNull(parentModelProcNode)) {
                    modelProcNode.setParentId(parentModelProcNode.getId());
                    modelProcNode.addParentIds(parentModelProcNode);
                    subFlowIds.add(parentModelProcNode.getId());
                } else {
                    modelProcNode.setParentId(-1l);
                }
                nodes.add(modelProcNode);
                nodeMap.put(id, modelProcNode);
            } else {
                // 保留
                reserve.add(id);
                if (Objects.nonNull(parentModelProcNode)) {
                    subFlowIds.add(parentModelProcNode.getId());
                }
            }
        });
        modelProcNodeService.removeProcNodesExclude(modelProcDef, parentModelProcNode, reserve);
        List<ModelProcNode> oldNodes = modelProcNodeService.querySubNodesByProcDefId(modelProcDef.getId(), parentModelProcNode);
        modelProcNodeService.saveBatch(nodes);
        if (!CollectionUtils.isEmpty(oldNodes)) {
            oldNodes.forEach(node -> {
                nodeMap.put(node.getInstanceId(), node);
            });
        }
        return nodeMap;
    }

    /**
     * 保存节点的配置
     *
     * @param modelProcDef
     * @param nodeMap
     * @param nodeConfigMetaDataMap
     */
    private List<NodeConfig> saveConfig(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap, Map<String, List<NodeConfigMetaData>> nodeConfigMetaDataMap, Set<Long> subFlowIds) {
        List<NodeConfig> nodeConfigs = Lists.newArrayList();
        nodeConfigMetaDataMap.forEach((id, list) -> {

            ModelProcNode modelProcNode = nodeMap.get(id);
            if (Objects.isNull(modelProcNode)) {
                throw new BusinessException("配置关联的算法节点不存在");
            }
            if (modelProcNode.isAdd()) {
                for (NodeConfigMetaData nodeConfigMetaData : list) {
                    NodeConfig nodeConfig = new NodeConfig();
                    nodeConfig.setModelProcDefId(modelProcDef.getId());
                    nodeConfig.setParamIndex(nodeConfigMetaData.getParamIndex());
                    nodeConfig.setParamName(nodeConfigMetaData.getParamName());
                    nodeConfig.setParamValue(nodeConfigMetaData.getParamValue());
                    nodeConfig.setModelProcNodeId(modelProcNode.getId());
                    nodeConfigs.add(nodeConfig);
                }
                if (modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.SUB_FLOW.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.FOR_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.WHILE_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.GROUP_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.PARTITION_CYCLE.getCode())) {
                    parseSubFlow(modelProcDef, modelProcNode, list, subFlowIds);
                }
            } else {
                // 主节点没有变化，有可能子流程里面节点出现变化
                if (modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.SUB_FLOW.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.FOR_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.WHILE_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.GROUP_CYCLE.getCode())
                        || modelProcNode.getModelProcNodeTypeName().equals(NodeTypeEnum.PARTITION_CYCLE.getCode())) {
                    parseSubFlow(modelProcDef, modelProcNode, list, subFlowIds);
                }
            }
        });
        nodeConfigService.saveBatch(nodeConfigs);
        return nodeConfigs;
    }

    private void parseSubFlow(ModelProcDef modelProcDef, ModelProcNode modelProcNode, List<NodeConfigMetaData> list, Set<Long> subFlowIds) {
        modelProcNode.setLeaf(false);
        // 如果是子流程
        if (list.size() != 1 && !list.get(0).getParamName().equals(CONTENT)) {
            throw new BusinessException("子流程只有一个参数,且参数名称content");
        }
        NodeConfigMetaData nodeConfigMetaData = list.get(0);
        String subFlowContent = nodeConfigMetaData.getParamValue();
        if (StringUtils.isNotEmpty(subFlowContent)) {
            AiModelMetaData aiModelMetaData = AiModelParser.parse(subFlowContent);
            Map<String, ModelProcNode> subNodeMap = saveMetaData(modelProcDef, aiModelMetaData, modelProcNode, subFlowIds);
            modelProcNode.setSubIds(subNodeMap.values().stream().map(ModelProcNode::getId).collect(Collectors.toList()));
            modelProcNodeService.updateById(modelProcNode);
        } else {
            throw new BusinessException("子流程未配置，无法解析");
        }
    }

    private void saveLine(ModelProcDef modelProcDef, Map<String, ModelProcNode> nodeMap, List<NodeLineMetaData> nodeLineMetaDataList, Map<String, NodeMetaData> nodeMetaDataMap) {
        List<ModelProcNodeLine> lines = Lists.newArrayList();
        nodeLineMetaDataList.forEach(nodeLineMetaData -> {
            ModelProcNodeLine modelProcNodeLine = new ModelProcNodeLine();
            modelProcNodeLine.setModelProcDefId(modelProcDef.getId());
            if (StringUtils.isNotEmpty(nodeLineMetaData.getSource())) {
                NodeMetaData nodeMetaData = nodeMetaDataMap.get(nodeLineMetaData.getFromNodeId());
                String mark = nodeMetaData.getMarks().get(nodeLineMetaData.getSource());
                if (StringUtils.isNotEmpty(mark)) {
                    modelProcNodeLine.setOutMark(mark);
                }
            }
            if (StringUtils.isNotEmpty(nodeLineMetaData.getTarget())) {
                NodeMetaData nodeMetaData = nodeMetaDataMap.get(nodeLineMetaData.getToNodeId());
                String mark = nodeMetaData.getMarks().get(nodeLineMetaData.getTarget());
                if (StringUtils.isNotEmpty(mark)) {
                    modelProcNodeLine.setInMark(mark);
                }
            }

            ModelProcNode fromNode = nodeMap.get(nodeLineMetaData.getFromNodeId());
            if (Objects.isNull(fromNode)) {
                throw new BusinessException("建模连线关联的算法起始节点不存在");
            }
            modelProcNodeLine.setFromNode(fromNode.getId());
            ModelProcNode toNode = nodeMap.get(nodeLineMetaData.getToNodeId());
            if (Objects.isNull(toNode)) {
                throw new BusinessException("建模连线关联的算法结束节点不存在");
            }
            modelProcNodeLine.setToNode(toNode.getId());
            modelProcNodeLine.setMark(nodeLineMetaData.getDirection());
            modelProcNodeLine.setAttachValue(nodeLineMetaData.getAttachValue());
            lines.add(modelProcNodeLine);
        });
        modelProcNodeLineService.saveBatch(lines);
    }

    /**
     * 删除流程及相关节点
     *
     * @param id
     */
    public void delete(Long id) {
        Long start = System.currentTimeMillis();
        LambdaQueryWrapper<ModelApp> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ModelApp::getFlowId, id);
        boolean flag = modelAppService.count(lambdaQueryWrapper) > 0 ? true : false;
        if (flag) {
            throw new BusinessException("当前流程被应用管理中所应用,不能删除！");
        }
        if (flowService.isExecutingForProcDef(id)) {
            throw new BusinessException("流程正在执行,不能删除！");
        }

        // 获取静态数据输入节点id - 避免后续删除该表
        List<Long> ids = modelProcNodeService.allReadNodeIds(id);
        // 删除数据集引用
        modelTableReferenceService.deleteReferenceByModelProc(id);
        //删除clickhouse数据集
        List<String> collectionList = modelProcNodeExecService.findCollectionsByModelProcDefId(id, ids);
        log.info("删除clickhouse结果集:{}", JSON.toJSONString(collectionList));
        // 采用rabbitmq异步删除，输出的clickhouse表太多，容易卡死, 具体代码参考 【ModelFlowDropClickHouseTableListener】
        rabbitTemplate.convertAndSend(topic, JSON.toJSONString(collectionList));
        //删除主流程
        modelProcDefDao.deleteById(id);
        //删除节点
        modelProcNodeDao.deleteByDefId(id);
        //删除配置
        nodeConfigDao.deleteByDefId(id);
        //删除连线
        modelProcNodeLineDao.deleteByDefId(id);
        //删除节点实例
        modelProcInstanceDao.deleteByDefId(id);
        //异步删除节点执行过程
        rabbitTemplate.convertAndSend(execTopic, id);
        //删除模型使用文件
        modelFileUseService.deleteByDefId(id);
        // 删除流程参数
        modelProcParamsService.deleteModelProcParams(id);
        // 删除流程版本
        modelProcDefVersionService.deleteByModelProcDefId(id);
        Long end = System.currentTimeMillis();
        log.info("删除流程总耗时:{}", end - start);
    }

    public List<ModelProcDef> getByModelProjectId(Long id) {
        LambdaQueryChainWrapper<ModelProcDef> lambda = new LambdaQueryChainWrapper<>(modelProcDefDao);
        return lambda.eq(ModelProcDef::getModelProjectId, id)
                .list();
    }

    public Map<String, List<String>> collection(Long instanceId) {
        return modelProcNodeExecService.findByInstanceId(instanceId);
    }

    public List<ModelProcNodeDTO> nodeList() {
        //类型集合
        List<ModelProcNodeType> modelProcNodeTypes = modelProcNodeTypeService.validNodeTypes();
        //替换 function_desc 字段中的&quot; 避免json解析异常
        modelProcNodeTypes = modelProcNodeTypes.stream().map(item -> {
            if (item.getFunctionDesc() != null && item.getFunctionDesc().contains("&quot;")) {
                item.setFunctionDesc(rep(item.getFunctionDesc()));
            }
            return item;
        }).collect(Collectors.toList());
        //模板集合
        List<NodeConfigTemplate> nodeConfigTemplates = nodeConfigTemplateService.list();
        return modelProcNodeTypes.stream().map(item -> {
            ModelProcNodeDTO modelProcNodeDTO = new ModelProcNodeDTO();
            List<NodeConfigTemplate> nodeConfigTemplateList = nodeConfigTemplates.stream().filter(t -> t.getModelProcNodeTypeId().equals(item.getId())).collect(Collectors.toList());
            modelProcNodeDTO.setModelProcNodeType(item);
            modelProcNodeDTO.setNodeConfigTemplateList(nodeConfigTemplateList);
            return modelProcNodeDTO;
        }).collect(Collectors.toList());
    }

    private String rep(String str){
        int i = 0;
        while (str.contains("&quot;")) {
            int idx = str.indexOf("&quot;");
            i++;
            String temp = i % 2 == 0 ? "”" : "“";
            str = str.substring(0,idx)+temp + str.substring(idx + 6);
        }
        return str;
    }

    public List<String> collectionByNodeId(Long nodeId, Long instanceId) {
        ModelProcNodeExec procNodeExec = modelProcNodeExecService.selectLastByNodeIdAndInstanceId(nodeId, instanceId);
        String resultCollections = procNodeExec.getResultCollections();
        return StringUtils.isEmpty(resultCollections) ? new ArrayList<>() : Arrays.asList(resultCollections.split(","));
    }


    public JSONObject columnTypeByNodeId(Long nodeId, Long instanceId) {
        ModelProcNodeExec procNodeExec = modelProcNodeExecService.selectLastByNodeIdAndInstanceId(nodeId, instanceId);
        String columnType = procNodeExec.getColumnType();
        return JSONObject.parseObject(columnType);
    }


    /**
     * 集合的时间节点列表 - 时间间隔: (最大时间 + 最小时间) / (表数据总数 / 10000)
     *
     * @param tableName 集合名称
     * @return java.util.List<java.lang.String>
     * @author ly
     */
    public List<String> splitTable(String tableName) {
        long limit = 10000L;
        // 获取id最大最小值
        BinaryTuple<Long, Long> idRange = clickHouseService.idRange(tableName);

        long minId = idRange.getData1();
        long maxId = idRange.getData2();
        if (maxId < 1) {
            return Arrays.asList(minId + "", maxId + "");
        }

        long level = maxId / limit;
        // 小于2层的
        if (level < 2) {
            return Arrays.asList(minId + "", maxId + "");
        }

        // 获取间隔
        long step = (maxId - minId) / level;

        // 由于大部分情况下，差值无法整除level，所以仅取值为level上一级，并最后添加最大值
        List<String> list = LongStream.range(0, level).mapToObj(i -> (i * step + 1) + "").collect(Collectors.toList());
        list.add((maxId + 1) + "");
        return list;
    }

    /**
     * 表数据获取
     *
     * @param tableName 表名
     * @param min       最小值
     * @param max       最大值
     * @param include   包含字段
     * @return java.util.List<com.alibaba.fastjson.JSONObject>
     * @author ly
     */
    public List<JSONObject> tableData(String tableName, String min, String max, String include) {
        final String[] split = include.split(",");
        if (split.length == 0) {
            return Lists.newArrayList();
        }
        JSONArray jsonArray = clickHouseService.selectDataByColumns(tableName, Lists.newArrayList(split), Long.parseLong(min), Long.parseLong(max));
        return jsonArray.toJavaList(JSONObject.class);
    }

    /**
     * 数据拆分，按照include(折线图、柱状图)
     *
     * @param tableName 表名
     * @param min       最小值
     * @param max       最大值
     * @param include   包含字段
     * @return HashMap<String, List < Object>>
     */
    public HashMap<String, List<Object>> tableDataSplit(String tableName, String min, String max, String include) {
        final String[] split = include.split(",");
        if (split.length == 0) {
            return new HashMap<>();
        }
        JSONArray jsonArray = clickHouseService.selectDataByColumns(tableName, Lists.newArrayList(split), Long.parseLong(min), Long.parseLong(max));
        List<JSONObject> objectList = jsonArray.toJavaList(JSONObject.class);
        final HashMap<String, List<Object>> result = new HashMap<>();
        for (String field : split) {
            result.put(field, new ArrayList<>());
        }
        for (JSONObject object : objectList) {
            for (String filed : split) {
                result.get(filed).add(object.get(filed));
            }
        }
        return result;
    }

    /**
     * 数据聚合，按照include（饼图）
     *
     * @param tableName 表名
     * @param min       最小值
     * @param max       最大值
     * @param include   包含字段（维度，度量）
     * @return HashMap<Object, Double>
     */
    public HashMap<Object, Double> tableDataGroup(String tableName, String min, String max, String include, int size) {
        final String OTHER = "other";
        final String[] fields = include.split(","); // split[0] 维度，split[1] 度量，
        if (fields.length != 2) {
            throw new BusinessException("需要选择维度和度量！");
        }
        final String field_0 = fields[0];
        final String field_1 = fields[1];
        JSONArray jsonArray = clickHouseService.selectDataByColumns(tableName, Lists.newArrayList(fields), Long.parseLong(min), Long.parseLong(max));
        List<JSONObject> objectList = jsonArray.toJavaList(JSONObject.class);

        final HashMap<Object, Double> result = new HashMap<>();
        for (JSONObject object : objectList) {
            Object dimension = object.get(field_0); // 维度
            if (dimension == null) {
                continue;
            }
            Double measurement;
            try {
                measurement = Double.parseDouble(object.get(field_1) + ""); // 度量
            } catch (Exception e) {
                throw new BusinessException("度量字段必须是数值类型！");
            }
            Double measurementOld = result.get(dimension) == null ? 0d : result.get(dimension);
            if (result.get(dimension) == null && result.size() > 10) {
                dimension = OTHER;
                measurementOld = result.get(dimension);
            } else if (result.get(dimension) == null && result.size() == 10) {
                dimension = OTHER;
                measurementOld = 0d;
            }
            result.put(dimension, measurementOld + measurement);
        }
        return result;
    }

    public List<ModelProcInstanceResultDTO> collectionByInstanceId(Long instanceId) {
        return modelProcNodeExecService.selectByInstanceId(instanceId);
    }

    /**
     * 发布流程
     *
     * @param modelProcPublishDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void publish(ModelProcPublishDTO modelProcPublishDTO) {
        ModelProcDefVersion modelProcDefVersion = modelProcDefVersionService.saveModelProcDefVersion(modelProcPublishDTO.getModelProcDefVersionDTO());
        long modelProcDefId = modelProcPublishDTO.getProcDefId();
        ModelProcDef modelProcDef = getById(modelProcDefId);

        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(modelProcDefId);
        Long flowCount = nodes.stream().filter(node -> NodeType.KAFKA_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();
        Long syncInCount = nodes.stream().filter(node -> NodeType.SYNC_INPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();
        Long syncOutCount = nodes.stream().filter(node -> NodeType.SYNC_OUTPUT.getCode().equalsIgnoreCase(node.getModelProcNodeTypeName())).count();

        //注意：如果同一个流程中同时包含多个满足条件节点处理
        if (syncInCount > 0 && syncOutCount ==1 ) {
            modelProcPublishDTO.setType(PublishAppType.SYNC);
        } else if (flowCount > 0) {
            modelProcPublishDTO.setType(PublishAppType.FLOW);
        } else {
            modelProcPublishDTO.setType(PublishAppType.BATCH);
        }
        modelProcPublishDTO.setFlowResource(modelProcDef.getFlowResource());
        modelProcPublishDTO.setMode(modelProcDef.getMode());
        modelProcPublishDTO.setCalcType(modelProcDef.getCalcType());
        // 节点、配置、连线等快照保存
        PublishModelProc proc = publishModelProcService.savePublishModelProc(modelProcPublishDTO);
        // 发布应用相关逻辑
        ModelApp modelApp = modelAppService.save(proc, modelProcDefVersion.getId(), modelProcPublishDTO);
        // 保存应用流程参数
        modelAppParamsService.saveModelAppParams(proc, modelApp.getId());
    }

    /**
     * 导出流程
     *
     * @param modelProcDefId
     * @return
     */
    public JSONObject exportProcDef(Long modelProcDefId) {
        ModelProcDef modelProcDef = getById(modelProcDefId);
        if (Objects.isNull(modelProcDef)) {
            throw new BusinessException("导出的流程不存在");
        }
        List<ModelProcNode> nodes = modelProcNodeService.queryNodesByProcDefId(modelProcDefId);
        List<Long> typeIds = nodes.stream().map(ModelProcNode::getModelProcNodeTypeId).distinct().collect(Collectors.toList());
        List<ModelProcNodeType> types = modelProcNodeTypeService.listByIds(typeIds);
        List<ModelProcParams> flowParams = modelProcParamsService.getProcDefParams(modelProcDefId);

        JSONObject result = new JSONObject();
        result.put(NODE_TYPE, types);
        result.put(CONTENT, modelProcDef.getContent());
        result.put(PARAMS, flowParams);
        return result;
    }

    /**
     * 导入流程
     *
     * @param modelProjectId
     * @param jsonObject
     * @return
     */
    @Transactional
    public ModelProcDef importProcDef(Long modelProjectId, String procDefName, JSONObject jsonObject, SysUser user) {
        ModelProject modelProject = modelProjectService.getById(modelProjectId);
        if (Objects.isNull(modelProject)) {
            throw new BusinessException("当前流程工程不存在");
        }
        String content = jsonObject.getString(CONTENT);
        List<ModelProcNodeType> types = jsonObject.getObject(NODE_TYPE, new TypeReference<List<ModelProcNodeType>>() {
        });
        Map<Long, ModelProcNodeType> allTypes = modelProcNodeTypeService.list().stream().collect(Collectors.toMap(ModelProcNodeType::getId, Function.identity()));
        for (ModelProcNodeType type : types) {
            if (Objects.isNull(allTypes.get(type.getId()))) {
                throw new BusinessException(String.format("算法【%s】节点类型不存在", type.getTypeName()));
            }
        }

        ModelProcDef modelProcDef = new ModelProcDef();
        modelProcDef.setName(procDefName);
        modelProcDef.setModelProjectId(modelProjectId);
        modelProcDef.setCurrentProcInstanceId(0l);
        modelProcDef.setContent(content);
        modelProcDef.setCreateTime(new Date());
        modelProcDef.setCreator(user.getUserName());
        modelProcDef.setTenantId(user.getTenantId());
        modelProcDef.setMode(getDefaultMode());
        save(modelProcDef);

        content = CharacterReplaceUtils.replaceCompareCharacter(content);
        AiModelMetaData aiModelMetaData = AiModelParser.parse(content);
        // 所有节点都是新增节点
        aiModelMetaData.getNodesMap().values().forEach(nodeMetaData -> {
            nodeMetaData.setNodeStatus(AlgorithmNodeStatus.CONFIGED.getStatus());
        });
        saveMetaData(modelProcDef, aiModelMetaData, null, Sets.newHashSet());
        List<ModelProcParams> params = jsonObject.getObject(PARAMS, new TypeReference<List<ModelProcParams>>() {
        });
        saveFlowParams(params, modelProcDef, user);
        return modelProcDef;
    }

    private void saveFlowParams(List<ModelProcParams> params, ModelProcDef modelProcDef, SysUser user) {
        params.forEach(param -> {
            param.setId(null);
            param.setModelProcDefId(modelProcDef.getId());
            param.setCreateTime(new Date());
            param.setUpdateTime(null);
            param.setCreator(user.getUserName());
        });
        modelProcParamsService.saveBatch(params);
    }

    /**
     * 获取对应工程下的相似流程id
     *
     * @param keyword    关键字
     * @param projectIds 工程id集合
     * @return 结果集
     */
    public List<Long> likeName(String keyword, Collection<Long> projectIds) {
        if (CharSequenceUtil.isBlank(keyword)) {
            return Collections.emptyList();
        }

        return lambdaQuery().select(ModelProcDef::getId)
                .like(ModelProcDef::getName, keyword)
                .in(CollUtil.isEmpty(projectIds), ModelProcDef::getModelProjectId, projectIds)
                .list()
                .stream().map(ModelProcDef::getId).collect(Collectors.toList());
    }

    /**
     * 获取名称
     *
     * @param ids id集合
     * @return 结果集
     */
    public Map<Long, String> nameMap(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }

        return lambdaQuery().in(ModelProcDef::getId, ids).list().stream()
                .collect(Collectors.toMap(ModelProcDef::getId, ModelProcDef::getName));
    }

    /**
     * 更新流程资源
     *
     * @param id
     * @param modelProcResourceDTO
     * @return
     */
    public ModelProcDef saveModelProcFlowResource(Long id, ModelProcResourceDTO modelProcResourceDTO) {
        boolean res = doResourceCheck(modelProcResourceDTO);
        if (!res) {
            throw new BusinessException("租户资源已用完，无法启动");
        }

        ModelProcDef modelProcDef = getById(id);
        modelProcDef.setFlowResource(modelProcResourceDTO.getFlowResource());
        modelProcDef.setMode(modelProcResourceDTO.getMode());
        updateById(modelProcDef);
        return modelProcDef;
    }

    /**
     * 更新流程执行次数
     *
     * @param id
     * @param cycleTimes
     * @return
     */
    public ModelProcDef updateProcFlowCycleTimes(Long id, Integer cycleTimes) {
        ModelProcDef modelProcDef = getById(id);
        modelProcDef.setCycleTimes(cycleTimes);
        updateById(modelProcDef);
        return modelProcDef;
    }

    /**
     * 更新流程计算类型
     *
     * @param id
     * @param calcType
     * @return
     */
    public ModelProcDef updateProcFlowCalcType(Long id, String calcType) {
        CalculateType calculateType = CalculateType.of(calcType);
        if (Objects.isNull(calculateType)) {
            throw new BusinessException(String.format("计算类型【%s】不存在", calcType));
        }
        ModelProcDef modelProcDef = getById(id);
        modelProcDef.setCalcType(calcType);
        updateById(modelProcDef);
        return modelProcDef;
    }

    /**
     * 检测单机模式的租户最大资源限制
     * @param modelProcResourceDTO
     * @return
     */
    private boolean doResourceCheck(ModelProcResourceDTO modelProcResourceDTO){
        Long tenantId = LoginHelper.getLoginUser().getTenantId();
        List<SysTenantResourceConfigVO> tenantMaxResource = sysTenantResourceService.listConfig(tenantId, "self");
        // tenantMaxResource 可能为空
        if (tenantMaxResource.isEmpty()) {
            throw new BusinessException("无法获取租户的最大资源限制，租户id：" + tenantId);
        }
        int[] sparkCpuMaxResInTenant = getSparkCpuMaxResInTenant(tenantMaxResource);
        if ("local".equals(modelProcResourceDTO.getMode())) {
            return modelProcResourceDTO.getFlowResource().getLong("cores") <= sparkCpuMaxResInTenant[0] && modelProcResourceDTO.getFlowResource().getLong("memoryGB") <= sparkCpuMaxResInTenant[1];
        } else {
            return true;
        }
    }

    private int[] getSparkCpuMaxResInTenant(List<SysTenantResourceConfigVO> resourceConfigVOS){
        int[] sparkCpuMaxRes = null;
        if(!CollectionUtil.isEmpty(resourceConfigVOS)) {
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

    /**
     * 修改流程名称
     *
     * @param modelProcDefModifyNameDTO
     * @param loginUser
     * @return
     */
    public ModelProcDef modifyName(ModelProcDefModifyNameDTO modelProcDefModifyNameDTO, SysUser loginUser) {
        ModelProcDef modelProcDef = Optional.ofNullable(modelProcDefDao.selectById(modelProcDefModifyNameDTO.getId()))
                .orElseThrow(() -> new BusinessException("该流程不存在"));
        //根据名称和name获取流程
        LambdaQueryChainWrapper<ModelProcDef> wrapper = new LambdaQueryChainWrapper<>(modelProcDefDao);
        List<ModelProcDef> existList = wrapper.eq(ModelProcDef::getName, modelProcDefModifyNameDTO.getName())
                .eq(ModelProcDef::getTenantId, loginUser.getTenantId())
                .list();
        if (!CollectionUtils.isEmpty(existList) && !existList.get(0).getId().equals(modelProcDef.getId())) {
            throw new BusinessException("该名称已存在");
        }
        modelProcDef.setName(modelProcDefModifyNameDTO.getName());
        modelProcDef.setUpdateTime(new Date());
        updateById(modelProcDef);
        return modelProcDef;
    }

    public void resetModelProcDefCurrentInstanceId(Long modelProcDefId) {
        baseMapper.resetModelProcDefCurrentInstanceId(modelProcDefId);
    }
}
