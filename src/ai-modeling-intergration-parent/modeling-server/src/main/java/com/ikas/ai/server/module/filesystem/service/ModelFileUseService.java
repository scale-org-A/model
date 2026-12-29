package com.ikas.ai.server.module.filesystem.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.filesystem.dao.ModelFileUseDao;
import com.ikas.ai.server.module.filesystem.dto.ModelFileUse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service("modelFileUseService")
public class ModelFileUseService extends ServiceImpl<ModelFileUseDao, ModelFileUse> {


    @Autowired
    private ModelFileUseDao modelFileUseDao;

    public void deleteByDefId(Long id) {
        modelFileUseDao.deleteByDefId(id);
    }

    public List<ModelFileUse> getModelFileUseList(Long modelId) {
        return lambdaQuery().in(ModelFileUse::getModelId, modelId).list();
    }


}