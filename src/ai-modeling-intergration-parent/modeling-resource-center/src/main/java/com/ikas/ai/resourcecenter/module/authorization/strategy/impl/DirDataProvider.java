package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDirDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDir;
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
public class DirDataProvider implements AuthDataProvider {

    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private AuthorizationDirDao authorizationDirDao;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.DIR;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {
        for (AuthorizationCommonReqDTO item : dtoSet) {
            AuthorizationDir authorizationDetail = buildAuthorizationEntity(authId, item);
            authorizationDirDao.insert(authorizationDetail);
        }
    }

    @Override
    public Map<String, List<AuthorizationDetailVO>> getDataAuthById(Long authId){
        List<AuthorizationDetailVO> detailList = authorizationDirDao.selectAuthorizationDirList(authId, LoginHelper.getTenantId());
        if(CollUtil.isNotEmpty(detailList)) {
            Map<String, List<AuthorizationDetailVO>> listMap = detailList.stream().collect(Collectors.groupingBy(AuthorizationDetailVO::getType));
            return listMap;
        }
        return null;
    }

    @Override
    public List<AuthorizationDetailVO> getAuthDetailByType(Long authId){
        return authorizationDirDao.getAuthApiListByAuthId(authId);
    }

    @Override
    public void deleteAuthorization(List<Authorization> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        list.forEach(item -> {
            LambdaQueryWrapper<AuthorizationDir> delWrapper = new LambdaQueryWrapper<>();
            delWrapper.eq(AuthorizationDir::getAuthorizationId, item.getId());
            authorizationDirDao.delete(delWrapper);
            authorizationDao.removeAuthorization(item.getId());
        });
    }

}
