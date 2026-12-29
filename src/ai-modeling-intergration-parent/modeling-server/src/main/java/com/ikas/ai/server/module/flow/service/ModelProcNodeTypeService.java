package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.ModelProcNodeTypeDao;
import com.ikas.ai.server.module.flow.model.ModelProcNodeType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 算法配置service
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:11
 * @Version: 1.0.0
 **/
@Service
public class ModelProcNodeTypeService extends ServiceImpl<ModelProcNodeTypeDao, ModelProcNodeType> {

    /**
     * 获取有效的算法节点
     *
     * @return
     */
    public List<ModelProcNodeType> validNodeTypes() {
        return list().stream().filter(t -> !t.getObsolete()).filter(ModelProcNodeType::getEnable).collect(Collectors.toList());
    }

}
