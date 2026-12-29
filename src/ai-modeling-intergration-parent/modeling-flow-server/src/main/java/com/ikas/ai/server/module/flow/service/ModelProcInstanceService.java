package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.framework.enums.FlowStatus;
import com.ikas.ai.framework.flow.FlowType;
import com.ikas.ai.server.module.flow.dao.ModelProcInstanceDao;
import com.ikas.ai.server.module.flow.enums.FlowInstanceType;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Description: 操作流程实例的service
 * @Author: qi.yilai
 * @Date: 2022/8/17 15:05
 * @Version: 1.0.0
 **/
@Service
@Slf4j
public class ModelProcInstanceService extends ServiceImpl<ModelProcInstanceDao, ModelProcInstance> {

    @Autowired
    private ModelProcDefService modelProcDefService;

    /**
     * 插入流程实例
     *
     * @param modelProcDef
     * @param userId
     * @param flowType
     * @return
     */
    public ModelProcInstance insert(ModelProcDef modelProcDef, FlowType flowType, long userId) {
        ModelProcInstance modelProcInstance = new ModelProcInstance();
        modelProcInstance.setModelProcDefId(modelProcDef.getId());
        modelProcInstance.setCreateTime(new Date());
        modelProcInstance.setCreator(userId);
        modelProcInstance.setStatus(FlowStatus.CREATED.getStatus());
        modelProcInstance.setType(FlowInstanceType.NORMAL.getType());
        modelProcInstance.setAppType((byte)0);
        modelProcInstance.setFlowType(flowType.name());
        modelProcInstance.setCurrentCycleTimes(1);
        modelProcInstance.setTenantId(modelProcDef.getTenantId());
        save(modelProcInstance);
        return modelProcInstance;
    }

    /**
     * 插入流程实例
     *
     * @param publishModelProc
     * @param userId
     * @param flowType
     * @return
     */
    public ModelProcInstance insert(PublishModelProc publishModelProc, FlowType flowType, long userId) {
        ModelProcInstance modelProcInstance = new ModelProcInstance();
        modelProcInstance.setModelProcDefId(publishModelProc.getModelProcDefId());
        modelProcInstance.setCreateTime(new Date());
        modelProcInstance.setCreator(userId);
        modelProcInstance.setStatus(FlowStatus.CREATED.getStatus());
        modelProcInstance.setType(FlowInstanceType.PUBLISH.getType());
        modelProcInstance.setAppType(publishModelProc.getType());
        modelProcInstance.setFlowType(flowType.name());
        modelProcInstance.setCurrentCycleTimes(1);
        modelProcInstance.setTenantId(publishModelProc.getTenantId());
        save(modelProcInstance);
        return modelProcInstance;
    }

    /**
     * 获取当前流程实例
     *
     * @param modelProcDefId
     * @return
     */
    public ModelProcInstance getCurrentModelProcInstance(Long modelProcDefId) {
        ModelProcDef modelProcDef = modelProcDefService.getById(modelProcDefId);
        LambdaQueryWrapper<ModelProcInstance> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(ModelProcInstance::getModelProcDefId, modelProcDefId);
        lambdaQueryWrapper.eq(ModelProcInstance::getId, modelProcDef.getCurrentProcInstanceId());
        ModelProcInstance modelProcInstance = baseMapper.selectOne(lambdaQueryWrapper);
        return  modelProcInstance;
    }
}
