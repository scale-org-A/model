package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.authorization.dao.*;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDB;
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
public class JdbcDataProvider implements AuthDataProvider {

    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private AuthorizationDBDao authorizationDBDao;


    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.JDBC;
    }


    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {
        List<AuthorizationDB> list = dtoSet.stream().map(item -> {
            AuthorizationDB authorizationDB = buildAuthorizationEntity(authId, item);
            authorizationDB.setId(IdUtil.getSnowflakeNextId());
            return authorizationDB;
        }).collect(Collectors.toList());
        authorizationDBDao.insertBatch(list);
    }

    @Override
    public Map<String, List<AuthorizationDetailVO>> getDataAuthById(Long authId){
        List<AuthorizationDetailVO> detailList = authorizationDBDao.selectAuthorizationDBList(authId, LoginHelper.getTenantId());
        if(CollUtil.isNotEmpty(detailList)) {
            Map<String, List<AuthorizationDetailVO>> listMap = detailList.stream().collect(Collectors.groupingBy(AuthorizationDetailVO::getType));
            return listMap;
        }
        return null;
    }

    @Override
    public List<AuthorizationDetailVO> getAuthDetailByType(Long authId){
        return authorizationDBDao.getAuthApiListByAuthId(authId);
    }

    @Override
    public void deleteAuthorization(List<Authorization> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        list.forEach(item -> {
            authorizationDao.removeDB(item.getId());
            authorizationDao.removeAuthorization(item.getId());
        });
    }

}
