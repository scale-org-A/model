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
 * @ClassName: FixComponentService
 * @description: 修复时序数据数据输出接口
 * @author: qi.yilai
 * @create: 2025-02-26 10:33
 */
@Service
@Slf4j
public class FixTimeSeriesComponentService {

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
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("time_series_data_source_out")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = nodeConfigService.getNodeConfigsByNodeId(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(def.getId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("tag_name");
                            nodeConfig1.setParamValue("gn");
                            nodeConfig1.setParamIndex(8l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            nodeConfigService.save(nodeConfig1);

                            NodeConfig nodeConfig2 = new NodeConfig();
                            nodeConfig2.setModelProcDefId(def.getId());
                            nodeConfig2.setModelProcNodeId(node.getId());
                            nodeConfig2.setParamName("output_type");
                            nodeConfig2.setParamValue("1");
                            nodeConfig2.setParamIndex(9l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig2));
                            nodeConfigService.save(nodeConfig2);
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
                List<ModelProcNode> nodes = allNodes.stream().filter(node -> node.getModelProcNodeTypeName().equals("time_series_data_source_out")).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(nodes)) {
                    nodes.stream().forEach(node -> {
                        List<NodeConfig> oldConfigs = configMap.get(node.getId());
                        if (!containConfig(oldConfigs)) {
                            NodeConfig nodeConfig1 = new NodeConfig();
                            nodeConfig1.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig1.setModelProcNodeId(node.getId());
                            nodeConfig1.setParamName("tag_name");
                            nodeConfig1.setParamValue("gn");
                            nodeConfig1.setParamIndex(8l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig1));
                            configs.add(nodeConfig1);

                            NodeConfig nodeConfig2 = new NodeConfig();
                            nodeConfig2.setModelProcDefId(node.getModelProcDefId());
                            nodeConfig2.setModelProcNodeId(node.getId());
                            nodeConfig2.setParamName("output_type");
                            nodeConfig2.setParamValue("1");
                            nodeConfig2.setParamIndex(9l);
                            log.info("新增节点配置成功，{}", JSON.toJSON(nodeConfig2));
                            configs.add(nodeConfig2);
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
            if (nodeType.equals("time_series_data_source_out")) {
                JSONArray configs = node.getJSONObject("data").getJSONArray("config");
                if (!contain(configs)) {
                    update = true;

                    JSONObject tag = new JSONObject();
                    tag.put("paramName", "tag_name");
                    tag.put("paramIndex", 8);
                    tag.put("paramValue", "gn");
                    tag.put("paramType", "string");
                    configs.add(tag);

                    JSONObject type = new JSONObject();
                    type.put("paramName", "output_type");
                    type.put("paramIndex", 9);
                    type.put("paramValue", "1");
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
            if (config.getString("paramName").equals("tag_name")) {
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
            if (nodeConfig.getParamName().equals("tag_name")) {
                return true;
            }
        }
        return false;
    }

}