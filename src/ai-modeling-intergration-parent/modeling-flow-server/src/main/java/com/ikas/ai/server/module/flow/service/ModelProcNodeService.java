package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeDao;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 算法节点service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:09
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeService extends ServiceImpl<ModelProcNodeDao, ModelProcNode> {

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
}
