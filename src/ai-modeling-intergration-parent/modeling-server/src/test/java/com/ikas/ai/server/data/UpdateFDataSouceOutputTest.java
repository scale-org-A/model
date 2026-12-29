package com.ikas.ai.server.data;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.google.common.collect.Maps;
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
 * @Description: 更新数据库输出
 * @Author: qi.yilai
 * @Date: 2024年9月9日15:30:22
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class UpdateFDataSouceOutputTest {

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
            Map<String, Integer> dataModeMap = Maps.newHashMap();
            boolean update = updateContent(root, dataModeMap);

            if (update) {
                log.info("流程【{}】更新画布", def.getName());
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("data_source_output")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(def.getId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("data_mode");
                            if (dataModeMap.containsKey(node.getInstanceId())) {
                                nodeConfig.setParamValue(dataModeMap.get(node.getInstanceId()).toString());
                            } else {
                                nodeConfig.setParamValue("0");
                            }
                            nodeConfig.setParamIndex(8l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            nodeConfigService.save(nodeConfig);
                        }
                    });
                }
            }
        });
    }

    private boolean updateContent(JSONObject root, Map<String, Integer> dataModeMap) {
        boolean update = false;
        JSONArray jsonArray = root.getJSONArray("nodes");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject node = jsonArray.getJSONObject(i);
            String nodeType = node.getJSONObject("data").getString("nodeTypeName");
            if (nodeType.equals("data_source_output")) {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                if (!contain(configs)) {
                    update = true;

                    JSONObject type = new JSONObject();
                    type.put("paramName", "data_mode");
                    type.put("paramIndex", 8);

                    if (node.getJSONObject("data").containsKey("data_mode")) {
                        int dataMode = node.getJSONObject("data").getInteger("data_mode");
                        type.put("paramValue", dataMode);
                        dataModeMap.put(node.getString("id"), dataMode);
                    } else {
                        type.put("paramValue", 0);
                    }
                    type.put("paramType", "int");
                    configs.add(type);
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
                    boolean updateSub = updateContent(subRoot, dataModeMap);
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
            Map<String, Integer> dataModeMap = Maps.newHashMap();
            boolean update = updateContent(root, dataModeMap);

            if (update) {
                log.info("应用【{}】更新画布", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper.set(PublishModelProc::getContent, JSON.toJSONString(root)).eq(PublishModelProc::getId, publish.getId()).update();

                List<ModelProcNode> allNodes = JSON.parseArray(publish.getNodes(), ModelProcNode.class);
                List<NodeConfig> configs = JSON.parseArray(publish.getConfigs(), NodeConfig.class);
                Map<Long, List<NodeConfig>> configMap = configs.stream().collect(Collectors.groupingBy(NodeConfig::getModelProcNodeId));
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("data_source_output")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig = new NodeConfig();
                            nodeConfig.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig.setModelProcNodeId(node.getId());
                            nodeConfig.setParamName("data_mode");
                            if (dataModeMap.containsKey(node.getInstanceId())) {
                                nodeConfig.setParamValue(dataModeMap.get(node.getInstanceId()).toString());
                            } else {
                                nodeConfig.setParamValue("0");
                            }
                            nodeConfig.setParamIndex(8l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig));
                            configs.add(nodeConfig);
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
            if (config.getString("paramName").equals("data_mode")) {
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
            if (nodeConfig.getParamName().equals("data_mode")) {
                return true;
            }
        }
        return false;
    }
}
