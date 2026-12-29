package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.framework.enums.AlgorithmNodeStatus;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeExecDao;
import com.ikas.ai.server.module.flow.enums.FlowInstanceType;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import com.ikas.ai.server.module.flow.model.ModelProcNode;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 节点实例执行服务类
 * @Author: qi.yilai
 * @Date: 2022/8/17 17:04
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeExecService extends ServiceImpl<ModelProcNodeExecDao, ModelProcNodeExec> {

    /**
     * 插入节点实例数据
     *
     * @param modelProcInstance
     * @param modelProcNode
     * @return
     */
    public ModelProcNodeExec saveModelProcNodeExec(ModelProcInstance modelProcInstance, ModelProcNode modelProcNode) {
        ModelProcNodeExec modelProcNodeExec = new ModelProcNodeExec();
        modelProcNodeExec.setModelProcInstanceId(modelProcInstance.getId());
        modelProcNodeExec.setModelProcDefId(modelProcInstance.getModelProcDefId());
        modelProcNodeExec.setModelProcNodeId(modelProcNode.getId());
        modelProcNodeExec.setType(FlowInstanceType.NORMAL.getType());
        modelProcNodeExec.setAppType((byte)0);
        modelProcNodeExec.setStatus(AlgorithmNodeStatus.CREATED.getStatus());
        save(modelProcNodeExec);
        return modelProcNodeExec;
    }

    /**
     * 插入节点实例数据
     *
     * @param modelProcInstance
     * @param modelProcNode
     * @return
     */
    public ModelProcNodeExec saveModelProcNodeExecForPublish(ModelProcInstance modelProcInstance, ModelProcNode modelProcNode, PublishModelProc publishModelProc) {
        ModelProcNodeExec modelProcNodeExec = new ModelProcNodeExec();
        modelProcNodeExec.setModelProcInstanceId(modelProcInstance.getId());
        modelProcNodeExec.setModelProcDefId(modelProcInstance.getModelProcDefId());
        modelProcNodeExec.setModelProcNodeId(modelProcNode.getId());
        modelProcNodeExec.setType(FlowInstanceType.PUBLISH.getType());
        modelProcNodeExec.setAppType(publishModelProc.getType());
        modelProcNodeExec.setStatus(AlgorithmNodeStatus.CREATED.getStatus());
        save(modelProcNodeExec);
        return modelProcNodeExec;
    }

    public List<ModelProcNodeExec> selectByInstanceId(Long instanceId) {
        //节点集合
        LambdaQueryChainWrapper<ModelProcNodeExec> lambdaQueryChainWrapper = lambdaQuery();
        List<ModelProcNodeExec> list = lambdaQueryChainWrapper.eq(ModelProcNodeExec::getModelProcInstanceId, instanceId)
                .list();
        return list;
    }
}
