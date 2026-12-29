package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeHistoryDao;
import com.ikas.ai.server.module.flow.model.ModelProcNodeHistory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 算法节点service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:09
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeHistoryService extends ServiceImpl<ModelProcNodeHistoryDao, ModelProcNodeHistory> {

    /**
     * 根据流程id 查询流程节点数据
     *
     * @param procDefId
     * @return
     */
    public List<ModelProcNodeHistory> queryNodesByProcDefId(Long procDefId) {
        LambdaQueryChainWrapper<ModelProcNodeHistory> lambdaQueryWrapper = lambdaQuery();
        return lambdaQueryWrapper.eq(ModelProcNodeHistory::getModelProcDefId, procDefId).list();
    }

    public List<ModelProcNodeHistory> queryNodesByProcDefIdAndInstanceId(Long flowId, Long id) {
        LambdaQueryChainWrapper<ModelProcNodeHistory> lambdaQueryWrapper = lambdaQuery();
        return lambdaQueryWrapper
                .eq(ModelProcNodeHistory::getModelProcDefId, flowId)
                .eq(ModelProcNodeHistory::getModelProcInstanceId, id)
                .list();
    }
}
