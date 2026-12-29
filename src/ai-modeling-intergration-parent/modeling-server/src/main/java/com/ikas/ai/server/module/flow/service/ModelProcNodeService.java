package com.ikas.ai.server.module.flow.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeDao;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 算法节点service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:09
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcNodeService extends ServiceImpl<ModelProcNodeDao, ModelProcNode> {

    @Autowired
    private NodeConfigService nodeConfigService;

    @Autowired
    private ModelProcNodeExecService modelProcNodeExecService;

    /**
     * 根据流程id 查询流程节点数据
     *
     * @param procDefId
     * @return
     */
    public List<ModelProcNode> queryNodesByProcDefId(long procDefId) {
        LambdaQueryChainWrapper<ModelProcNode> lambdaQueryWrapper = lambdaQuery();
        return lambdaQueryWrapper.eq(ModelProcNode::getModelProcDefId, procDefId).list();
    }

    /**
     * 查询某个流程节点子节点
     *
     * @param procDefId
     * @param parentModelProcNode
     * @return
     */
    public List<ModelProcNode> querySubNodesByProcDefId(long procDefId, ModelProcNode parentModelProcNode) {
        LambdaQueryChainWrapper<ModelProcNode> lambdaQueryWrapper = lambdaQuery();
        if (Objects.isNull(parentModelProcNode)) {
            lambdaQueryWrapper.eq(ModelProcNode::getParentId, -1);
        } else {
            lambdaQueryWrapper.eq(ModelProcNode::getParentId, parentModelProcNode.getId());
        }
        return lambdaQueryWrapper.eq(ModelProcNode::getModelProcDefId, procDefId).list();
    }

    /**
     * 删除流程节点
     *
     * @param modelProcDef
     * @param parentModelProcNode
     * @param instanceIds
     */
    public void removeProcNodesExclude(ModelProcDef modelProcDef, ModelProcNode parentModelProcNode, List<String> instanceIds) {
        LambdaQueryChainWrapper<ModelProcNode> lambdaQueryChainWrapper = lambdaQuery();
        lambdaQueryChainWrapper.eq(ModelProcNode::getModelProcDefId, modelProcDef.getId());
        if (Objects.isNull(parentModelProcNode)) {
            lambdaQueryChainWrapper.eq(ModelProcNode::getParentId, -1);
        } else {
            lambdaQueryChainWrapper.eq(ModelProcNode::getParentId, parentModelProcNode.getId());
        }
        lambdaQueryChainWrapper.notIn(!instanceIds.isEmpty(), ModelProcNode::getInstanceId, instanceIds);
        log.info("exclude ids={}", JSON.toJSON(instanceIds));
        List<ModelProcNode> nodes = lambdaQueryChainWrapper.list();
        if (!nodes.isEmpty()) {
            // 删除exec
            modelProcNodeExecService.deleteProcNodeExec(modelProcDef.getCurrentProcInstanceId(), nodes);
        }
        List<Long> ids = nodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
        if (!ids.isEmpty()) {
            // 清理配置，节点
            nodeConfigService.removeNodeConfig(modelProcDef.getId(), ids);
            super.removeByIds(ids);
        }
    }

    /**
     * 删除所有无效子流程节点
     *
     * @param modelProcDef
     * @param parentIds
     */
    public void removeProcSubNodesExclude(ModelProcDef modelProcDef, Set<Long> parentIds) {
        LambdaQueryChainWrapper<ModelProcNode> lambdaQueryChainWrapper = lambdaQuery();
        lambdaQueryChainWrapper.eq(ModelProcNode::getModelProcDefId, modelProcDef.getId());
        lambdaQueryChainWrapper.ne(ModelProcNode::getParentId, -1);
        lambdaQueryChainWrapper.notIn(!parentIds.isEmpty(), ModelProcNode::getParentId, parentIds);
        List<ModelProcNode> nodes = lambdaQueryChainWrapper.list();
        if (!nodes.isEmpty()) {
            // 删除exec
            modelProcNodeExecService.deleteProcNodeExec(modelProcDef.getCurrentProcInstanceId(), nodes);
        }
        List<Long> ids = nodes.stream().map(ModelProcNode::getId).collect(Collectors.toList());
        if (!ids.isEmpty()) {
            // 清理配置，节点
            nodeConfigService.removeNodeConfig(modelProcDef.getId(), ids);
            log.info("删除不需要的子节点", JSON.toJSONString(ids));
            super.removeByIds(ids);
        }
    }

    /**
     * 获取所有静态数据输入节点id
     *
     * @param defId 流程id
     * @return java.util.List<java.lang.Long>
     * @author ly
     */
    public List<Long> allReadNodeIds(Long defId) {
        return lambdaQuery().select(ModelProcNode::getId)
                .eq(ModelProcNode::getModelProcDefId, defId)
                .eq(ModelProcNode::getModelProcNodeTypeId, 1)
                .list().stream().map(ModelProcNode::getId).collect(Collectors.toList());
    }
}
