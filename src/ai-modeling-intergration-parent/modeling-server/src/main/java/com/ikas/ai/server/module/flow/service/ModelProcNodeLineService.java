package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeLineDao;
import com.ikas.ai.server.module.flow.model.ModelProcNodeLine;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 算法连线的service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:09
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeLineService extends ServiceImpl<ModelProcNodeLineDao, ModelProcNodeLine> {

    /**
     * 获取所有流程节点的连线
     *
     * @param procDefId
     * @return
     */
    public List<ModelProcNodeLine> getLinesByProcDefId(long procDefId) {
        return lambdaQuery().eq(ModelProcNodeLine::getModelProcDefId, procDefId).list();
    }

    /**
     * 删除连线
     *
     * @param procDefId
     * @param nodeIds
     */
    public void removeLines(Long procDefId, List<Long> nodeIds) {
        lambdaUpdate().eq(ModelProcNodeLine::getModelProcDefId, procDefId).and((lambdaQueryWrapper) -> {
            lambdaQueryWrapper.in(ModelProcNodeLine::getFromNode, nodeIds).or().in(ModelProcNodeLine::getToNode, nodeIds);
        }).remove();
    }
}
