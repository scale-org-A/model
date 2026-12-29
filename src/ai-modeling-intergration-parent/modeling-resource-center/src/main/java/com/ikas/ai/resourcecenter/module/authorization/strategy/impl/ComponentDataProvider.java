package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.components.dao.CustomComponentMapper;
import com.ikas.ai.resourcecenter.module.components.model.po.CustomComponent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
public class ComponentDataProvider implements AuthDataProvider {

    @Resource
    private CustomComponentMapper customComponentMapper;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.COMPONENT;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {

    }

    @Override
    public String getObjectName(Long objectId){
        CustomComponent component = customComponentMapper.selectById(objectId);
        if(component != null){
            return component.getCompName();
        }
        return null;
    }
}
