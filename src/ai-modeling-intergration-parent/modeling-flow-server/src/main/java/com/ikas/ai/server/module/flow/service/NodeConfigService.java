package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.NodeConfigDao;
import com.ikas.ai.server.module.flow.model.NodeConfig;
import org.springframework.stereotype.Service;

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
     * 根据流程id 获取流程整个配置列表
     * @param procDefId
     * @return
     */
    public List<NodeConfig> getNodeConfigsByProcDefId(long procDefId) {
        return lambdaQuery().eq(NodeConfig::getModelProcDefId, procDefId).list();
    }
}
