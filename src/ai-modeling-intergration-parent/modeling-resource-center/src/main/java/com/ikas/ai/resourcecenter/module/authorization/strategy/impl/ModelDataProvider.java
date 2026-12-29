package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.ModelDao;
import com.ikas.ai.resourcecenter.module.modelmarket.model.Model;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
public class ModelDataProvider implements AuthDataProvider {

    @Resource
    private ModelDao modelDao;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.MODEL;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {

    }

    @Override
    public String getObjectName(Long objectId){
        Model model = modelDao.selectById(objectId);
        if(model!=null){
            return model.getName();
        }
        return null;
    }
}
