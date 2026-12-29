package com.ikas.ai.server.module.flow.service.fix;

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
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @ClassName: StatusChangeRecognizeComponentService
 * @description: 修复状态变更识别
 * @author: qi.yilai
 * @create: 2025-04-15 15:12
 */
@Slf4j
@Service
public class StatusChangeRecognizeComponentService {

    @Resource
    private ModelProcDefService modelProcDefService;

    @Resource
    private ModelProcNodeService modelProcNodeService;

    @Resource
    private NodeConfigService nodeConfigService;

    @Resource
    private PublishModelProcService publishModelProcService;

    public void updateFlow() {
        List<ModelProcDef> list = modelProcDefService.list();
        list.stream().forEach(def -> {
            String content = def.getContent();
            JSONObject root = JSON.parseObject(content);
            boolean update = updateContent(root);

            if (update) {
                log.info("流程【{}】更新画布", def.getName());
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("status_change_recognize")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(def.getId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("anomaly_logical_operator");
                            nodeConfig1.setParamValue("and");
                            nodeConfig1.setParamIndex(9l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            nodeConfigService.save(nodeConfig1);

                            NodeConfig nodeConfig2 = new NodeConfig();
                            nodeConfig2.setModelProcDefId(def.getId());
                            nodeConfig2.setModelProcNodeId(node.getId());
                            nodeConfig2.setParamName("anomaly_least_count");
                            nodeConfig2.setParamValue("1");
                            nodeConfig2.setParamIndex(10l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig2));
                            nodeConfigService.save(nodeConfig2);

                            NodeConfig nodeConfig3 = new NodeConfig();
                            nodeConfig3.setModelProcDefId(def.getId());
                            nodeConfig3.setModelProcNodeId(node.getId());
                            nodeConfig3.setParamName("anomaly_conditions");
                            nodeConfig3.setParamValue("[]");
                            nodeConfig3.setParamIndex(11l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig3));
                            nodeConfigService.save(nodeConfig3);

                            NodeConfig nodeConfig4 = new NodeConfig();
                            nodeConfig4.setModelProcDefId(def.getId());
                            nodeConfig4.setModelProcNodeId(node.getId());
                            nodeConfig4.setParamName("delay");
                            nodeConfig4.setParamValue("3600");
                            nodeConfig4.setParamIndex(12l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig4));
                            nodeConfigService.save(nodeConfig4);
                        }
                    });
                }
            }
        });
    }

    public void updateApp() {
        List<PublishModelProc> publishs = publishModelProcService.list();
        publishs.stream().forEach(publish -> {
            String content = publish.getContent();
            JSONObject root = JSON.parseObject(content);
            boolean update = updateContent(root);

            if (update) {
                log.info("应用【{}】更新画布", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper.set(PublishModelProc::getContent, JSON.toJSONString(root)).eq(PublishModelProc::getId, publish.getId()).update();

                List<ModelProcNode> allNodes = JSON.parseArray(publish.getNodes(), ModelProcNode.class);
                List<NodeConfig> configs = JSON.parseArray(publish.getConfigs(), NodeConfig.class);
                Map<Long, List<NodeConfig>> configMap = configs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("status_change_recognize")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        if (!containConfig(oldConfigs)) {

                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("anomaly_logical_operator");
                            nodeConfig1.setParamValue("and");
                            nodeConfig1.setParamIndex(9l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            configs.add(nodeConfig1);

                            NodeConfig nodeConfig2 = new NodeConfig();
                            nodeConfig2.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig2.setModelProcNodeId(node.getId());
                            nodeConfig2.setParamName("anomaly_least_count");
                            nodeConfig2.setParamValue("1");
                            nodeConfig2.setParamIndex(10l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig2));
                            configs.add(nodeConfig2);

                            NodeConfig nodeConfig3 = new NodeConfig();
                            nodeConfig3.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig3.setModelProcNodeId(node.getId());
                            nodeConfig3.setParamName("anomaly_conditions");
                            nodeConfig3.setParamValue("[]");
                            nodeConfig3.setParamIndex(11l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig3));
                            configs.add(nodeConfig3);

                            NodeConfig nodeConfig4 = new NodeConfig();
                            nodeConfig4.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig4.setModelProcNodeId(node.getId());
                            nodeConfig4.setParamName("delay");
                            nodeConfig4.setParamValue("3600");
                            nodeConfig4.setParamIndex(12l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig4));
                            configs.add(nodeConfig4);
                        }
                    });
                }
                log.info("应用【{}】更新configs", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper1 = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper1.set(PublishModelProc::getConfigs, JSON.toJSONString(configs)).eq(PublishModelProc::getId, publish.getId()).update();
            }
        });
    }

    private boolean updateContent(JSONObject root) {
        boolean update = false;
        JSONArray jsonArray = root.getJSONArray("nodes");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject node = jsonArray.getJSONObject(i);
            String nodeType = node.getJSONObject("data").getString("nodeTypeName");
            if (nodeType.equals("status_change_recognize")) {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                if (!contain(configs)) {
                    update = true;

                    JSONObject tag = new JSONObject();
                    tag.put("paramName", "anomaly_logical_operator");
                    tag.put("paramIndex", 9);
                    tag.put("paramValue", "and");
                    tag.put("paramType", "string");
                    configs.add(tag);

                    JSONObject type = new JSONObject();
                    type.put("paramName", "anomaly_least_count");
                    type.put("paramIndex", 10);
                    type.put("paramValue", "1");
                    type.put("paramType", "int");
                    configs.add(type);

                    JSONObject conditions = new JSONObject();
                    conditions.put("paramName", "anomaly_conditions");
                    conditions.put("paramIndex", 11);
                    conditions.put("paramValue", "[]");
                    conditions.put("paramType", "string");
                    configs.add(conditions);

                    JSONObject delay = new JSONObject();
                    delay.put("paramName", "delay");
                    delay.put("paramIndex", 12);
                    delay.put("paramValue", "3600");
                    delay.put("paramType", "int");
                    configs.add(delay);

                }
            } else if (nodeType.equals("sub_flow")) {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                if (configs.isEmpty()) {
                    continue;
                }
                JSONObject config = configs.getJSONObject(0);
                String subContent = config.getString("paramValue");
                if (StringUtils.isNotEmpty(subContent)) {
                    JSONObject subRoot = JSON.parseObject(subContent);
                    boolean updateSub = updateContent(subRoot);
                    if (updateSub) {
                        config.put("paramValue", subRoot.toJSONString());
                        update = updateSub || update;
                    }
                }
            }
        }
        return update;
    }

    private boolean contain(JSONArray array) {
        for (int i = 0; i < array.size(); i ++) {
            JSONObject config = array.getJSONObject(i);
            if (Objects.isNull(config.getString("paramName"))) {
                return true;
            }
            if (config.getString("paramName").equals("anomaly_logical_operator")) {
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
            if (nodeConfig.getParamName().equals("anomaly_logical_operator")) {
                return true;
            }
        }
        return false;
    }
}