package com.ikas.ai.server.data;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.redis.utils.RedisUtil;
import com.ikas.ai.server.module.data.constants.DataSetConstants;
import com.ikas.ai.server.module.data.dao.DataSetStoreDAO;
import com.ikas.ai.server.module.data.entity.DataSetStore;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelTableReference;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.*;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Description: 数据集测试类
 * @Author: qi.yilai
 * @Date: 2023/9/18 13:45
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class DatasetTest {

    @Autowired
    private DataSetStoreDAO dataSetStoreDAO;

    @Autowired
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcNodeService modelProcNodeService;

    @Autowired
    private NodeConfigService nodeConfigService;

    @Autowired
    private PublishModelProcService publishModelProcService;

    @Autowired
    private ModelTableReferenceService modelTableReferenceService;

    @Test
    public void updateRedisData() {
        List<DataSetStore> stores = dataSetStoreDAO.selectList(new LambdaQueryWrapper<>());
        stores.forEach(dataSetStore -> {
            String columnsKey = String.format(DataSetConstants.DATASET_CLICKHOUSE_COLUMNS, dataSetStore.getDistributeCollection());
            RedisUtil.listRightPushAll(columnsKey, JSON.parseArray(dataSetStore.getColumns()));
            log.info("{}修复成功", columnsKey);
        });
    }

    /**
     * 更新流程
     */
    @Test
    public void updateFlow() {
        List<ModelProcDef> list = modelProcDefService.list();
        list.stream().forEach(def -> {
            boolean update = false;
            String content = def.getContent();
            JSONObject root = JSON.parseObject(content);
            JSONArray jsonArray = root.getJSONArray("nodes");
            for (int i = 0; i < jsonArray.size(); i ++) {
                JSONObject node = jsonArray.getJSONObject(i);
                String nodeType = node.getJSONObject("data").getString("nodeTypeName");
                if (nodeType.equals("read_data")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    if (!contain(configs)) {
                        update = true;
                        JSONObject type = new JSONObject();
                        type.put("paramName", "type");
                        type.put("paramIndex", 2);
                        type.put("paramValue", getType(configs));
                        type.put("paramType", "int");
                        configs.add(type);
                    }
                }
            }
            if (update) {
                log.info("流程{}更新画布, content ={}", def.getName(), JSON.toJSONString(root));
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> readDataNodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("read_data")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(readDataNodes)) {
                    readDataNodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        if (!containConfig(oldConfigs)) {
                            com.ikas.ai.common.model.NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(def.getId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("type");
                            nodeConfig.setParamValue(getType(oldConfigs));
                            nodeConfig.setParamIndex(2l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            nodeConfigService.save(nodeConfig);
                        }
                    });
                }
            }
        });
    }

    @Test
    public void updateApp() {
        List<PublishModelProc> publishs = publishModelProcService.list();
        publishs.stream().forEach(publish -> {
            boolean update = false;
            String content = publish.getContent();
            JSONObject root = JSON.parseObject(content);
            JSONArray jsonArray = root.getJSONArray("nodes");
            for (int i = 0; i < jsonArray.size(); i ++) {
                JSONObject node = jsonArray.getJSONObject(i);
                String nodeType = node.getJSONObject("data").getString("nodeTypeName");
                if (nodeType.equals("read_data")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    if (!contain(configs)) {
                        update = true;
                        JSONObject type = new JSONObject();
                        type.put("paramName", "type");
                        type.put("paramIndex", 2);
                        type.put("paramValue", getType(configs));
                        type.put("paramType", "int");
                        configs.add(type);
                    }
                }
            }
            if (update) {
                log.info("应用{}更新画布, content ={}", publish.getName(), JSON.toJSONString(root));
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper.set(PublishModelProc::getContent, JSON.toJSONString(root)).eq(PublishModelProc::getId, publish.getId()).update();

                List<ModelProcNode> allNodes = JSON.parseArray(publish.getNodes(), ModelProcNode.class);
                List<NodeConfig> configs = JSON.parseArray(publish.getConfigs(), NodeConfig.class);
                Map<Long, List<NodeConfig>> configMap = configs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
                List<ModelProcNode> readDataNodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("read_data")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(readDataNodes)) {
                    readDataNodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        if (!containConfig(oldConfigs)) {
                            com.ikas.ai.common.model.NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("type");
                            nodeConfig.setParamValue(getType(oldConfigs));
                            nodeConfig.setParamIndex(2l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            configs.add(nodeConfig);
                        }
                    });
                }
                log.info("应用{}更新configs, configs ={}", publish.getName(), JSON.toJSONString(configs));
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper1 = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper1.set(PublishModelProc::getConfigs, JSON.toJSONString(configs)).eq(PublishModelProc::getId, publish.getId()).update();
            }
        });
    }

    private boolean contain(JSONArray array) {
        for (int i = 0; i < array.size(); i ++) {
            JSONObject config = array.getJSONObject(i);
            if (Objects.isNull(config.getString("paramName"))) {
                return true;
            }
            if (config.getString("paramName").equals("type")) {
                return true;
            }
        }
        return false;
    }

    private int getType(JSONArray array) {
        for (int i = 0; i < array.size(); i ++) {
            JSONObject config = array.getJSONObject(i);
            if (config.getString("paramName").equals("table_name")) {
                if (Objects.isNull(config.getString("paramValue"))) {
                    return 0;
                }
                return config.getString("paramValue").startsWith("copyCollection") ? 2 : (config.getString("paramValue").startsWith("datasetFile") ? 0 : 1);
            }
        }
        return 0;
    }

    private boolean containConfig(List<NodeConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return false;
        }
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamValue().equals("type")) {
                return true;
            }
        }
        return false;
    }

    private String getType(List<NodeConfig> configs) {
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamName().equals("table_name")) {
                if (Objects.isNull(nodeConfig.getParamValue())) {
                    return "0";
                }
                return nodeConfig.getParamValue().startsWith("copyCollection") ? "2" : (nodeConfig.getParamValue().startsWith("datasetFile") ? "0" : "1");
            }
        }
        return "0";
    }

    @Test
    public void saveTableReferenceForPublish() {
        List<PublishModelProc> publishs = publishModelProcService.list();
        publishs.stream().forEach(publish -> {
            List<ModelProcNode> allNodes = JSON.parseArray(publish.getNodes(), ModelProcNode.class);
            List<NodeConfig> configs = JSON.parseArray(publish.getConfigs(), NodeConfig.class);
            Map<Long, List<NodeConfig>> configMap = configs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
            List<ModelProcNode> readDataNodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("read_data")).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(readDataNodes)) {
                readDataNodes.stream().forEach(node -> {
                    List<NodeConfig> oldConfigs = configMap.get(node.getId());
                    NodeConfig tableNameConfig = findTableNameConfig(oldConfigs);
                    NodeConfig tableTypeConfig = findTableTypeConfig(oldConfigs);
                    ModelTableReference modelTableReference = new ModelTableReference();
                    modelTableReference.setTableName(tableNameConfig.getParamValue());
                    modelTableReference.setTableNameType(Integer.parseInt(tableTypeConfig.getParamValue()));
                    modelTableReference.setReferenceId(publish.getId());
                    modelTableReference.setReferenceType(ModelTableReferenceService.REFERENCE_TYPE_APP);
                    if (!modelTableReferenceService.containTableReference(modelTableReference)) {
                        modelTableReferenceService.save(modelTableReference);
                    }
                });
            }
        });
    }

    @Test
    public void saveTableReferenceForProc() {
        List<ModelProcDef> list = modelProcDefService.list();
        list.stream().forEach(def -> {
            List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
            List<ModelProcNode> readDataNodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("read_data")).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(readDataNodes)) {
                readDataNodes.stream().forEach(node -> {
                    List<NodeConfig> configs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                    NodeConfig tableNameConfig = findTableNameConfig(configs);
                    NodeConfig tableTypeConfig = findTableTypeConfig(configs);
                    if (Objects.nonNull(tableNameConfig) && Objects.nonNull(tableTypeConfig)) {
                        ModelTableReference modelTableReference = new ModelTableReference();
                        modelTableReference.setTableName(tableNameConfig.getParamValue());
                        modelTableReference.setTableNameType(Integer.parseInt(tableTypeConfig.getParamValue()));
                        modelTableReference.setReferenceId(def.getId());
                        modelTableReference.setReferenceType(ModelTableReferenceService.REFERENCE_TYPE_FLOW);
                        if (!modelTableReferenceService.containTableReference(modelTableReference)) {
                            modelTableReferenceService.save(modelTableReference);
                        }
                    }
                });
            }
        });
    }

    private NodeConfig findTableNameConfig(List<NodeConfig> configs) {
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamName().equals("table_name")) {
                return nodeConfig;
            }
        }
        return null;
    }

    private NodeConfig findTableTypeConfig(List<NodeConfig> configs) {
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamName().equals("type")) {
                return nodeConfig;
            }
        }
        return null;
    }
}
