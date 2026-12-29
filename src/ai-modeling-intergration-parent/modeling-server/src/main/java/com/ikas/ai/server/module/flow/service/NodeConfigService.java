package com.ikas.ai.server.module.flow.service;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.NodeConfigDao;
import com.ikas.ai.common.model.NodeConfig;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @Description: 算法配置service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:11
 * @Version: 1.0.0
 **/
@Service
public class NodeConfigService extends ServiceImpl<NodeConfigDao, NodeConfig> {

    /**
     * 移除节点配置
     *
     * @param modelProcDefId
     * @param nodeIds
     */
    public void removeNodeConfig(Long modelProcDefId, List<Long> nodeIds) {
        LambdaQueryWrapper<NodeConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(NodeConfig::getModelProcDefId, modelProcDefId).in(NodeConfig::getModelProcNodeId, nodeIds);
        baseMapper.delete(lambdaQueryWrapper);
    }

    /**
     * 根据节点id查询节点配置
     *
     * @param nodeId
     * @return
     */
    public List<NodeConfig> getNodeConfigsByNodeId(Long nodeId) {
        LambdaQueryWrapper<NodeConfig> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(NodeConfig::getModelProcNodeId, nodeId);
        return list(lambdaQueryWrapper);
    }

    /**
     * 根据节点id查询节点配置
     *
     * @param nodeIds nodeIds
     * @return 结果集
     */
    public List<NodeConfig> listByNodeIds(List<Long> nodeIds) {
        if (CollUtil.isEmpty(nodeIds)) {
            return Collections.emptyList();
        }
        return lambdaQuery().in(NodeConfig::getModelProcNodeId, nodeIds).list();
    }

    /**
     * 流程id获取节点
     *
     * @param modelDefId
     * @return
     */
    public List<NodeConfig> listByDefId(Long modelDefId) {
        return lambdaQuery().in(NodeConfig::getModelProcDefId, modelDefId).list();
    }
}
