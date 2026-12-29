package com.ikas.ai.server.data;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.google.common.collect.Lists;
import com.ikas.ai.common.model.NodeConfig;
import com.ikas.ai.common.utils.StringUtil;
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
 * @Description: 更新时序数据输出
 * @Author: qi.yilai
 * @Date: 2023/9/18 13:45
 * @Version: 1.0.0
 **/
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Slf4j
public class UpdateFlowForTimeSeriesDataSourceOutputTest {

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
                if (nodeType.equals("time_series_data_source_out")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    JSONObject subTableNameMapping = findConfig(configs);
                    if (Objects.nonNull(subTableNameMapping)) {
                        String value = subTableNameMapping.getString("paramValue");
                        if (!StringUtil.isEmpty(value)) {
                            JSONArray subTableValue = JSON.parseArray(value);
                            for (int j = 0; j < subTableValue.size(); j ++) {
                                JSONObject obj = subTableValue.getJSONObject(j);
                                if (!obj.containsKey("create")) {
                                    obj.put("create", false);
                                    obj.put("tag_info", Lists.newArrayList());
                                    update = true;
                                }
                            }
                            subTableNameMapping.put("paramValue", JSON.toJSONString(subTableValue));
                        }
                    }
                }
            }
            if (update) {
                log.info("流程【{}】更新画布", def.getName());
                LambdaUpdateChainWrapper<ModelProcDef> lambdaUpdateChainWrapper = new LambdaUpdateChainWrapper<>(modelProcDefService.getBaseMapper());
                lambdaUpdateChainWrapper.set(ModelProcDef::getContent, JSON.toJSONString(root)).eq(ModelProcDef::getId, def.getId()).update();

                List<ModelProcNode> allNodes = modelProcNodeService.queryNodesByProcDefId(def.getId());
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("time_series_data_source_out")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        NodeConfig config = findConfig(oldConfigs);
                        if (Objects.nonNull(config)) {
                            JSONArray subTableNameMapping = JSONArray.parseArray(config.getParamValue());
                            for (int j = 0; j < subTableNameMapping.size(); j ++) {
                                JSONObject obj = subTableNameMapping.getJSONObject(j);
                                if (!obj.containsKey("create")) {
                                    obj.put("create", false);
                                    obj.put("tag_info", Lists.newArrayList());
                                }
                            }
                            config.setParamValue(subTableNameMapping.toJSONString());
                            log.info("更新节点配置成功，{}", JSON.toJSON(config));
                            nodeConfigService.updateById(config);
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
                if (nodeType.equals("time_series_data_source_out")) {
                    JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                    JSONObject subTableNameMapping = findConfig(configs);
                    if (Objects.nonNull(subTableNameMapping)) {
                        String value = subTableNameMapping.getString("paramValue");
                        if (!StringUtil.isEmpty(value)) {
                            JSONArray subTableValue = JSON.parseArray(value);
                            for (int j = 0; j < subTableValue.size(); j ++) {
                                JSONObject obj = subTableValue.getJSONObject(j);
                                if (!obj.containsKey("create")) {
                                    obj.put("create", false);
                                    obj.put("tag_info", Lists.newArrayList());
                                    update = true;
                                }
                            }
                            subTableNameMapping.put("paramValue", JSON.toJSONString(subTableValue));
                        }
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
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("time_series_data_source_out")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        NodeConfig config = findConfig(oldConfigs);
                        if (Objects.nonNull(config)) {

                            JSONArray subTableNameMapping = JSONArray.parseArray(config.getParamValue());
                            for (int j = 0; j < subTableNameMapping.size(); j ++) {
                                JSONObject obj = subTableNameMapping.getJSONObject(j);
                                if (!obj.containsKey("create")) {
                                    obj.put("create", false);
                                    obj.put("tag_info", Lists.newArrayList());
                                }
                            }
                            config.setParamValue(subTableNameMapping.toJSONString());
                        }
                    });
                }
                log.info("应用【{}】更新configs", publish.getName());
                LambdaUpdateChainWrapper<PublishModelProc> lambdaUpdateChainWrapper1 = new LambdaUpdateChainWrapper<>(publishModelProcService.getBaseMapper());
                lambdaUpdateChainWrapper1.set(PublishModelProc::getConfigs, JSON.toJSONString(configs)).eq(PublishModelProc::getId, publish.getId()).update();
            }
        });
    }

    private JSONObject findConfig(JSONArray array) {
        for (int i = 0; i < array.size(); i++) {
            JSONObject config = array.getJSONObject(i);
            if (Objects.isNull(config.getString("paramName"))) {
                continue;
            }
            if (config.getString("paramName").equals("sub_table_name_mapping")) {
                return config;
            }
        }
        return null;
    }

    private NodeConfig findConfig(List<NodeConfig> oldConfigs) {
        for (int i = 0; i < oldConfigs.size(); i++) {
            NodeConfig config = oldConfigs.get(i);
            if (config.getParamName().equals("sub_table_name_mapping")) {
                return config;
            }
        }
        return null;
    }
}
