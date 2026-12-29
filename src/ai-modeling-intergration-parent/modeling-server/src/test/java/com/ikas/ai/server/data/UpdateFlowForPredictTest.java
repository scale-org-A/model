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
import org.apache.commons.lang3.StringUtils;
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
 * @Description: 更新条件判断
 * @Author: qi.yilai
 * @Date: 2024年9月9日15:30:22
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class UpdateFlowForPredictTest {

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
            String content = def.getContent();
            JSONObject root = JSON.parseObject(content);
            boolean update = updateContent(root);

            if (update) {
                log.info("流程【{}】更新画布", def.getName());
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("predict")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        NodeConfig nodeConfig = getConfig(oldConfigs);
                        if (Objects.nonNull(nodeConfig)) {
                            List<String> expressions = JSONArray.parseArray(nodeConfig.getParamValue(), String.class);
                            if (!isUpdated(expressions)) {
                                JSONArray newArray = getNewValue(expressions);
                                nodeConfig.setParamValue(newArray.toJSONString());
                                nodeConfigService.updateById(nodeConfig);
                            }
                        }
                    });
                }
            }
        });
    }

    private boolean updateContent(JSONObject root) {
        boolean update = false;
        JSONArray jsonArray = root.getJSONArray("nodes");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject node = jsonArray.getJSONObject(i);
            String nodeType = node.getJSONObject("data").getString("nodeTypeName");
            if (nodeType.equals("predict")) {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                JSONObject config = getConfig(configs);
                if (Objects.nonNull(config)) {
                    List<String> expressions = JSONArray.parseArray(config.getString("paramValue"), String.class);
                    if (!isUpdated(expressions)) {
                        JSONArray newArray = getNewValue(expressions);
                        config.put("paramValue", newArray.toJSONString());
                        update = true;
                    }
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

    @Test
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
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("predict")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        NodeConfig nodeConfig = getConfig(oldConfigs);
                        if (Objects.nonNull(nodeConfig)) {
                            List<String> expressions = JSONArray.parseArray(nodeConfig.getParamValue(), String.class);
                            if (!isUpdated(expressions)) {
                                JSONArray newArray = getNewValue(expressions);
                                nodeConfig.setParamValue(newArray.toJSONString());
                            }
                        }
                    });
                }
                log.info("应用【{}】更新configs", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper1 = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper1.set(PublishModelProc::getConfigs, JSON.toJSONString(configs)).eq(PublishModelProc::getId, publish.getId()).update();
            }
        });
    }

    private boolean isUpdated(List<String> expressions) {
        if (CollectionUtils.isEmpty(expressions)) {
            return true;
        }
        String expression = expressions.get(0);
        if (expression.contains("left") && expression.contains("operator") && expression.contains("right")) {
            return true;
        }
        return false;
    }

    private JSONObject getConfig(JSONArray array) {
        for (int i = 0; i < array.size(); i ++) {
            JSONObject config = array.getJSONObject(i);
            if (Objects.isNull(config.getString("paramName"))) {
                continue;
            }
            if (config.getString("paramName").equals("expressions")) {
                return config;
            }
        }
        return null;
    }

    private JSONArray getNewValue(List<String> expressions) {
        JSONArray jsonArray = new JSONArray();
        expressions.forEach(expression -> {
            String[] array = StringUtils.split(expression, " ");
            JSONObject object = new JSONObject();
            object.put("left", array[0]);
            object.put("operator", array[1]);
            object.put("right", array[2]);
            jsonArray.add(object);
        });
        return jsonArray;
    }

    private NodeConfig getConfig(List<NodeConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return null;
        }
        for (NodeConfig nodeConfig : configs) {
            if (nodeConfig.getParamName().equals("expressions")) {
                return nodeConfig;
            }
        }
        return null;
    }
}
