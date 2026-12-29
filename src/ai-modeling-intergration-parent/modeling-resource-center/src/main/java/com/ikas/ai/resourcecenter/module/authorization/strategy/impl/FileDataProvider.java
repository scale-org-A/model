package com.ikas.ai.resourcecenter.module.authorization.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationFileDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationFile;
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
public class FileDataProvider implements AuthDataProvider {

    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private AuthorizationFileDao authorizationFileDao;

    @Override
    public AuthTypeEnum key() {
        return AuthTypeEnum.FILE;
    }

    @Override
    public void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet) {
        for (AuthorizationCommonReqDTO item : dtoSet) {
            AuthorizationFile authorizationDetail = buildAuthorizationEntity(authId, item);
            authorizationFileDao.insert(authorizationDetail);
        }
    }

    @Override
    public Map<String, List<AuthorizationDetailVO>> getDataAuthById(Long authId){
        List<AuthorizationDetailVO> detailList = authorizationFileDao.selectAuthorizationFileList(authId, LoginHelper.getTenantId());
        if(CollUtil.isNotEmpty(detailList)) {
            Map<String, List<AuthorizationDetailVO>> listMap = detailList.stream().collect(Collectors.groupingBy(AuthorizationDetailVO::getType));
            return listMap;
        }
        return null;
    }

    @Override
    public List<AuthorizationDetailVO> getAuthDetailByType(Long authId){
        return authorizationFileDao.getAuthApiListByAuthId(authId);
    }

    @Override
    public void deleteAuthorization(List<Authorization> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        list.forEach(item -> {
            LambdaQueryWrapper<AuthorizationFile> delWrapper = new LambdaQueryWrapper<>();
            delWrapper.eq(AuthorizationFile::getAuthorizationId, item.getId());
            authorizationFileDao.delete(delWrapper);
            authorizationDao.removeAuthorization(item.getId());
        });
    }

}
