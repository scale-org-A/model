package com.ikas.ai.server.data;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import com.ikas.ai.server.module.flow.service.ModelProcDefService;
import com.ikas.ai.server.module.flow.service.ModelProcNodeService;
import com.ikas.ai.server.module.flow.service.NodeConfigService;
import com.ikas.ai.server.module.flow.service.PublishModelProcService;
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
 * @Description: 更新时序数据输入
 * @Author: qi.yilai
 * @Date: 2023/9/18 13:45
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class UpdateFlowForKafkaInputTest {

    @Autowired
    private ModelProcDefService modelProcDefService;

    @Autowired
    private ModelProcNodeService modelProcNodeService;

    @Autowired
    private NodeConfigService nodeConfigService;

    @Autowired
    private PublishModelProcService publishModelProcService;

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
                if (nodeType.equals("kafka_input")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    if (!contain(configs)) {
                        update = true;
                        JSONObject type = new JSONObject();
                        type.put("paramName", "batch_type");
                        type.put("paramIndex", 12);
                        type.put("paramValue", "1");
                        type.put("paramType", "int");

                        JSONObject type1 = new JSONObject();
                        type1.put("paramName", "batch_type_value");
                        type1.put("paramIndex", 13);
                        type1.put("paramValue", "3");
                        type1.put("paramType", "int");

                        configs.add(type);
                        configs.add(type1);
                    }
                }
            }
            if (update) {
                log.info("流程【{}】更新画布", def.getName());
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("kafka_input")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(def.getId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("batch_type");
                            nodeConfig.setParamValue("1");
                            nodeConfig.setParamIndex(12l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            nodeConfigService.save(nodeConfig);

                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(def.getId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("batch_type_value");
                            nodeConfig1.setParamValue("3");
                            nodeConfig1.setParamIndex(13l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            nodeConfigService.save(nodeConfig1);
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
                if (nodeType.equals("kafka_input")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    if (!contain(configs)) {
                        update = true;
                        JSONObject type = new JSONObject();
                        type.put("paramName", "batch_type");
                        type.put("paramIndex", 12l);
                        type.put("paramValue", "1");
                        type.put("paramType", "int");
                        configs.add(type);

                        JSONObject type1 = new JSONObject();
                        type1.put("paramName", "batch_type_value");
                        type1.put("paramIndex", 13l);
                        type1.put("paramValue", "3");
                        type1.put("paramType", "int");
                        configs.add(type1);
                    }
                }
            }
            if (update) {
                log.info("应用【{}】更新画布", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper.set(PublishModelProc::getContent, JSON.toJSONString(root)).eq(PublishModelProc::getId, publish.getId()).update();

                List<ModelProcNode> allNodes = JSON.parseArray(publish.getNodes(), ModelProcNode.class);
                List<NodeConfig> configs = JSON.parseArray(publish.getConfigs(), NodeConfig.class);
                Map<Long, List<NodeConfig>> configMap = configs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("kafka_input")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("batch_type");
                            nodeConfig.setParamValue("1");
                            nodeConfig.setParamIndex(12l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            configs.add(nodeConfig);

                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("batch_type_value");
                            nodeConfig1.setParamValue("3");
                            nodeConfig1.setParamIndex(13l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            configs.add(nodeConfig1);
                        }
                    });
                }
                log.info("应用【{}】更新configs", publish.getName());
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
            if (config.getString("paramName").equals("batch_type")) {
                return true;
            }
        }
        return false;
    }

    private boolean containConfig(List<NodeConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return false;
        }
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamName().equals("batch_type")) {
                return true;
            }
        }
        return false;
    }
}
