package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeDao;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeExecDao;
import com.ikas.ai.server.module.flow.dto.ModelProcInstanceResultDTO;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Description: 节点实例执行服务类
 * @Author: qi.yilai
 * @Date: 2022/8/17 17:04
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcNodeExecService extends ServiceImpl<ModelProcNodeExecDao, ModelProcNodeExec> {

    @Autowired
    private ModelProcNodeDao modelProcNodeDao;

    @Autowired
    private ModelProcNodeExecDao modelProcNodeExecDao;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Value("${proc.async.delete.topic}")
    private String topic;

    /**
     * 获取某个流程实例的节点实例数据
     *
     * @param modelProcInstanceId
     * @return
     */
    public List<ModelProcNodeExec> getModelProcNodeExec(long modelProcInstanceId) {
        return lambdaQuery().eq(ModelProcNodeExec::getModelProcInstanceId, modelProcInstanceId).list();
    }

    /**
     * 获取所有建模产生的数据集
     *
     * @return
     */
    public List<ModelProcNodeExec> getAllModelProcNodeExecForModel() {
        return lambdaQuery().select(ModelProcNodeExec::getResultCollections).eq(ModelProcNodeExec::getType, (byte)1).isNotNull(ModelProcNodeExec::getResultCollections).ne(ModelProcNodeExec::getResultCollections, "").list();
    }

    public ModelProcNodeExec selectLastByNodeIdAndInstanceId(Long nodeId, Long instanceId) {
        LambdaQueryChainWrapper<ModelProcNodeExec> lambdaQueryChainWrap = new LambdaQueryChainWrapper<>(modelProcNodeExecDao);
        List<ModelProcNodeExec> list = lambdaQueryChainWrap.eq(ModelProcNodeExec::getModelProcNodeId, nodeId)
                .eq(ModelProcNodeExec::getModelProcInstanceId, instanceId)
                .orderByDesc(ModelProcNodeExec::getModelProcInstanceId)
                .list();
        return list.stream().findFirst().orElse(new ModelProcNodeExec());
    }

    /**
     * 指定节点 获取collection
     *
     * @param modelProcDefId
     * @param excludeNodeIds
     * @return
     */
    public List<String> findCollectionsByModelProcDefId(Long modelProcDefId, List<Long> excludeNodeIds) {
        //节点集合
        List<ModelProcNodeExec> list = modelProcNodeExecDao.selectByModelProcDefId(modelProcDefId);
        List<String> collections = Lists.newArrayList();
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }

        List<ModelProcNodeExec> nodeExecs = list.stream().filter(e -> !excludeNodeIds.contains(e.getModelProcNodeId())).collect(Collectors.toList());
        nodeExecs.stream().forEach(exec -> {
            List<String> value = StringUtils.isNotBlank(exec.getResultCollections()) ? Arrays.asList(exec.getResultCollections().split(",")) : new ArrayList<>();
            collections.addAll(value);
        });
        return collections;
    }

    /**
     * 根据流程实例 获取collection
     *
     * @param instanceId
     * @return
     */
    public Map<String, List<String>> findByInstanceId(Long instanceId) {
        //节点集合
        LambdaQueryChainWrapper<ModelProcNodeExec> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(modelProcNodeExecDao);
        List<ModelProcNodeExec> list = lambdaQueryChainWrapper.eq(ModelProcNodeExec::getModelProcInstanceId, instanceId).list();
        Map<String, List<String>> map = Maps.newHashMap();
        if (CollectionUtils.isEmpty(list)) {
            return map;
        }
        Map<Long, ModelProcNodeExec> nodeExecMap = list.stream().collect(Collectors.toMap(ModelProcNodeExec::getModelProcNodeId, exec -> exec));
        nodeExecMap.keySet().forEach(key -> {
            ModelProcNodeExec result = nodeExecMap.get(key);
            List<String> value = StringUtils.isNotBlank(result.getResultCollections()) ? Arrays.asList(result.getResultCollections().split(",")) : new ArrayList<>();
            map.put(key.toString(), value);
        });
        return map;
    }

    /**
     * 获取节点输入字段
     *
     * @param instanceId 实例id
     * @param procId     流程id
     * @param nodeId     节点id
     * @return java.util.List<java.lang.String>
     * @author ly
     */
    public List<String> getOutput(Long instanceId, Long procId, Long nodeId) {
        List<ModelProcNodeExec> list = lambdaQuery().select(ModelProcNodeExec::getResult)
                .eq(ModelProcNodeExec::getModelProcInstanceId, instanceId)
                .eq(ModelProcNodeExec::getModelProcDefId, procId)
                .eq(ModelProcNodeExec::getModelProcNodeId, nodeId)
                .list();

        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        return list.stream().flatMap(n -> {
            JSONObject object = JSONObject.parseObject(n.getResult());
            if (!object.containsKey("input_var")) {
                return Stream.empty();
            }
            return Stream.of((String) object.get("input_var"));
        }).collect(Collectors.toList());
    }

    public List<ModelProcInstanceResultDTO> selectByInstanceId(Long instanceId) {
        //节点集合
        LambdaQueryChainWrapper<ModelProcNodeExec> lambdaQueryChainWrapper = new LambdaQueryChainWrapper<>(modelProcNodeExecDao);
        List<ModelProcNodeExec> list = lambdaQueryChainWrapper.eq(ModelProcNodeExec::getModelProcInstanceId, instanceId)
                .list();
        Map<Long, ModelProcNodeExec> nodeExecMap = list.stream().collect(Collectors.toMap(ModelProcNodeExec::getModelProcNodeId, exec -> exec));
        List<ModelProcInstanceResultDTO> modelProces = new ArrayList<>();
        //节点id集合
        List<Long> nodeIdList = list.stream().map(ModelProcNodeExec::getModelProcNodeId).collect(Collectors.toList());
        List<ModelProcNode> modelProcNodeList = modelProcNodeDao.selectBatchIds(nodeIdList);
        Map<Long, ModelProcNode> nodeMap = modelProcNodeList.stream().collect(Collectors.toMap(ModelProcNode::getId, node -> node));
        nodeExecMap.keySet().forEach(key -> {
            ModelProcInstanceResultDTO modelProcInstanceResultDTO = new ModelProcInstanceResultDTO();
            ModelProcNodeExec result = nodeExecMap.get(key);
            List<String> value = StringUtils.isNotBlank(result.getResultCollections()) ? Arrays.asList(result.getResultCollections().split(",")) : new ArrayList<>();
            modelProcInstanceResultDTO.setModelProcNodeId(key);
            modelProcInstanceResultDTO.setModelProcNode(nodeMap.get(result.getModelProcNodeId()));
            modelProcInstanceResultDTO.setResultCollections(value);
            modelProces.add(modelProcInstanceResultDTO);
        });
        return modelProces;
    }

    /**
     * 清除执行状态
     *
     * @param modelProcInstanceId
     * @param nodes
     */
    public void deleteProcNodeExec(long modelProcInstanceId, List<ModelProcNode> nodes) {
        List<Long> ids = nodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
        Map<Long, ModelProcNode> nodeMap = nodes.stream().collect(Collectors.toMap(ModelProcNode::getId, Function.identity()));

        LambdaQueryChainWrapper<ModelProcNodeExec> lambdaQueryChainWrapper = lambdaQuery();
        lambdaQueryChainWrapper.eq(ModelProcNodeExec::getModelProcInstanceId, modelProcInstanceId);
        lambdaQueryChainWrapper.in(ModelProcNodeExec::getModelProcNodeId, ids);
        List<ModelProcNodeExec> nodeExecs = lambdaQueryChainWrapper.list();

        List<String> collections = Lists.newArrayList();
        if (!nodeExecs.isEmpty()) {
            for (ModelProcNodeExec modelProcNodeExec : nodeExecs) {
                ModelProcNode modelProcNode = nodeMap.get(modelProcNodeExec.getModelProcNodeId());
                // 静态数据输入的collection 不进行删除
                if (Objects.isNull(modelProcNode) || modelProcNode.getModelProcNodeTypeId() == 1) {
                    continue;
                }
                List<String> value = StringUtils.isNotBlank(modelProcNodeExec.getResultCollections()) ? Arrays.asList(modelProcNodeExec.getResultCollections().split(",")) : new ArrayList<>();
                collections.addAll(value);
            }
        }
        if (!collections.isEmpty()) {
            // 采用rabbitmq异步删除，输出的clickhouse表太多，容易卡死, 具体代码参考 【ModelFlowDropClickHouseTableListener】
            rabbitTemplate.convertAndSend(topic, JSON.toJSONString(collections));
        }

        LambdaUpdateChainWrapper<ModelProcNodeExec> lambdaUpdate = lambdaUpdate();
        lambdaUpdate.eq(ModelProcNodeExec::getModelProcInstanceId, modelProcInstanceId);
        lambdaUpdate.in(ModelProcNodeExec::getModelProcNodeId, ids);
        lambdaUpdate.remove();
    }

    /**
     * 根据实例id删除没有意义的 ModelProcNodeExec数据
     *
     * @param maxModelProcInstanceId
     */
    public Integer deleteProcNodeExecSmallerThanFlowInstanceId(Long maxModelProcInstanceId) {
        return modelProcNodeExecDao.deleteProcNodeExecSmallerThanFlowInstanceId(maxModelProcInstanceId);
    }

    /**
     * 获取流程参数
     *
     * @param modelProcInstanceId
     * @param modelProcNodeId
     * @return
     */
    public JSONObject getRuntimeFlowParam(Long modelProcInstanceId, Long modelProcNodeId) {
        ModelProcNodeExec modelProcNodeExec = selectLastByNodeIdAndInstanceId(modelProcNodeId, modelProcInstanceId);
        if (Objects.isNull(modelProcNodeExec) || StringUtils.isEmpty(modelProcNodeExec.getProps())) {
            return new JSONObject();
        } else {
            return JSONObject.parseObject(modelProcNodeExec.getProps());
        }
    }

    public Integer deleteByDefIdLimit(Long modelProcDefId) {
        return modelProcNodeExecDao.deleteByDefIdLimit(modelProcDefId);
    }
}
