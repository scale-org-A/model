package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeHistoryDao;
import com.ikas.ai.server.module.flow.model.ModelProcNodeHistory;
import org.springframework.stereotype.Service;

/**
 * @Description: 算法节点service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:09
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeHistoryService extends ServiceImpl<ModelProcNodeHistoryDao, ModelProcNodeHistory> {

    /**
     * 移除历史节点
     *
     * @param modelProcDefId
     * @param modelProcInstanceId
     */
    public void removeProcNodeHistory(Long modelProcDefId, Long modelProcInstanceId) {
        LambdaQueryWrapper<ModelProcNodeHistory> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(ModelProcNodeHistory::getModelProcDefId, modelProcDefId);
        lambdaQueryWrapper.eq(ModelProcNodeHistory::getModelProcInstanceId, modelProcInstanceId);
        remove(lambdaQueryWrapper);
    }

}
