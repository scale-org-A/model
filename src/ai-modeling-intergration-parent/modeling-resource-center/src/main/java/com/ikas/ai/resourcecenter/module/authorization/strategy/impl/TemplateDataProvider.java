package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateDao;
import com.ikas.ai.resourcecenter.module.template.model.Template;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Set;

@Component
public class TemplateDataProvider implements AuthDataProvider {

    @Resource
    private TemplateDao templateDao;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.TEMPLATE;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {

    }

    @Override
    public String getObjectName(Long objectId){
        Template template = templateDao.selectById(objectId);
        if(template != null){
            return template.getName();
        }
        return null;
    }

}
