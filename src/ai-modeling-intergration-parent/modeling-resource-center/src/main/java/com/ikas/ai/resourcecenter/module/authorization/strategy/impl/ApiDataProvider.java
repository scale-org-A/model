package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationApiDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationApi;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ApiDataProvider implements AuthDataProvider {

    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private AuthorizationApiDao authorizationApiDao;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.API;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {
        for (AuthorizationCommonReqDTO item : dtoSet) {
            AuthorizationApi authorizationDB = buildAuthorizationEntity(authId, item);
            authorizationApiDao.insert(authorizationDB);
        }
    }

    @Override
    public Map<String, List<AuthorizationDetailVO>> getDataAuthById(Long authId){
        List<AuthorizationDetailVO> detailList = authorizationApiDao.selectAuthorizationApiList(authId, LoginHelper.getTenantId());
        if(CollUtil.isNotEmpty(detailList)) {
            Map<String, List<AuthorizationDetailVO>> listMap = detailList.stream().collect(Collectors.groupingBy(AuthorizationDetailVO::getType));
            return listMap;
        }
        return null;
    }

    @Override
    public List<AuthorizationDetailVO> getAuthDetailByType(Long authId){
        return authorizationApiDao.getAuthApiListByAuthId(authId);
    }

    @Override
    public void deleteAuthorization(List<Authorization> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        list.forEach(item -> {
            LambdaQueryWrapper<AuthorizationApi> delWrapper = new LambdaQueryWrapper<>();
            delWrapper.eq(AuthorizationApi::getAuthorizationId, item.getId());
            authorizationApiDao.delete(delWrapper);
            authorizationDao.removeAuthorization(item.getId());
        });
    }

}
