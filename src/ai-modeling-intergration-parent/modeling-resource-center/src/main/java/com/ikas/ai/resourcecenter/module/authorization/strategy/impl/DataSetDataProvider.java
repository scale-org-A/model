package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.dataset.dao.DataSetDAO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
public class DataSetDataProvider implements AuthDataProvider {

    @Resource
    private DataSetDAO dataSetDAO;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.DATASET;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {

    }

    @Override
    public String getObjectName(Long objectId){
        DataSet dataSet = dataSetDAO.selectById(objectId);
        if(dataSet != null){
            return dataSet.getName();
        }
        return null;
    }
}
