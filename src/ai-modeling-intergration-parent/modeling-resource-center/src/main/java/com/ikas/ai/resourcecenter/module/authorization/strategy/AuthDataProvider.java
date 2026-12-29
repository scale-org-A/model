package com.ikas.ai.resourcecenter.module.authorization.strategy;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.*;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.AuthorizationCommonReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.DataAuthorizationReqDTO;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.utils.AppContextUtil;

import java.util.*;

public interface AuthDataProvider {

    AuthTypeEnum key();

    /**
     * 新增或更新授权信息
     * @param dataAuthorizationReqDTO
     * @return
     */
    default Long saveOrUpdateAuthorization(DataAuthorizationReqDTO dataAuthorizationReqDTO){
        String username = LoginHelper.getUsername();
        Long tenantId = LoginHelper.getTenantId();
        Long objectId = dataAuthorizationReqDTO.getObjectId();
        Boolean isPublic = dataAuthorizationReqDTO.getIsPublic();
        String type = dataAuthorizationReqDTO.getType().toUpperCase();

        LambdaQueryWrapper<Authorization> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Authorization::getObjectId, objectId);
        queryWrapper.eq(Authorization::getType, type);
        queryWrapper.eq(Authorization::getTenantId, tenantId);
        AuthorizationService authorizationService = AppContextUtil.getBean(AuthorizationService.class);
        Authorization authorization = authorizationService.getOne(queryWrapper);
        if(Objects.isNull(authorization)){
            System.out.println("authorization为空");
            authorization = Authorization.builder().type(type).objectId(objectId).isPublic(isPublic).createBy(username).updateBy(username).createTime(new Date()).updateTime(new Date()).build();
            authorizationService.save(authorization);
        } else {
            System.out.println("authorization不为空");
            authorization.setIsPublic(isPublic);
            if(StringUtil.isBlank(authorization.getCreateBy())){
                authorization.setCreateBy(username);
                authorization.setCreateTime(new Date());
            }
            authorization.setUpdateBy(username);
            authorization.setUpdateTime(new Date());
            authorizationService.updateById(authorization);
        }
        return authorization.getId();
    }

    //构建实体对象
    default <T>T buildAuthorizationEntity(Long authId, AuthorizationCommonReqDTO item){
        Long tenantId = LoginHelper.getTenantId();
        Long orgId = item.getOrgId();
        Long roleId = item.getRoleId();
        Long groupId = item.getGroupId();
        Long userId = item.getUserId();
        String typeAuth = item.getType();
        switch (key()){
            case JDBC:
                AuthorizationDB authorizationDB = AuthorizationDB
                        .builder()
                        .type(typeAuth)
                        .authorizationId(authId)
                        .groupId(groupId == null ? 0L : groupId)
                        .orgId(orgId == null ? 0L : orgId)
                        .roleId(roleId == null ? 0L : roleId)
                        .userId(userId == null ? 0L : userId)
                        .tenantId(tenantId)
                        .build();
                return (T)authorizationDB;
            case API:
                AuthorizationApi authorizationApi = AuthorizationApi
                        .builder()
                        .type(typeAuth)
                        .authorizationId(authId)
                        .groupId(groupId == null ? 0L : groupId)
                        .orgId(orgId == null ? 0L : orgId)
                        .roleId(roleId == null ? 0L : roleId)
                        .userId(userId == null ? 0L : userId)
                        .tenantId(tenantId)
                        .build();
                return (T)authorizationApi;
            case FILE:
                AuthorizationFile authorizationDetail = AuthorizationFile
                        .builder()
                        .type(typeAuth)
                        .authorizationId(authId)
                        .groupId(groupId == null ? 0L : groupId)
                        .orgId(orgId == null ? 0L : orgId)
                        .roleId(roleId == null ? 0L : roleId)
                        .userId(userId == null ? 0L : userId)
                        .tenantId(tenantId)
                        .build();
                 return (T)authorizationDetail;
            case DIR:
                AuthorizationDir authorizationDir = AuthorizationDir
                        .builder()
                        .type(typeAuth)
                        .authorizationId(authId)
                        .groupId(groupId == null ? 0L : groupId)
                        .orgId(orgId == null ? 0L : orgId)
                        .roleId(roleId == null ? 0L : roleId)
                        .userId(userId == null ? 0L : userId)
                        .tenantId(tenantId)
                        .build();
                return (T)authorizationDir;
            case STREAM:
                AuthorizationStream authorizationStream = AuthorizationStream
                        .builder()
                        .type(typeAuth)
                        .authorizationId(authId)
                        .groupId(groupId == null ? 0L : groupId)
                        .orgId(orgId == null ? 0L : orgId)
                        .roleId(roleId == null ? 0L : roleId)
                        .userId(userId == null ? 0L : userId)
                        .tenantId(tenantId)
                        .build();
                return (T)authorizationStream;
            default:
                throw new BusinessException("参数错误");
        }
    }

    void insertAuthorizationDetail(Long authId, Set<AuthorizationCommonReqDTO> dtoSet);

    /**
     * 获取授权详情
     * @param authId
     * @return
     */
    default Map<String, List<AuthorizationDetailVO>> getDataAuthById(Long authId){
        return null;
    }

    default List<AuthorizationDetailVO> getAuthDetailByType(Long authId){
        return null;
    }

    /**
     * 删除授权信息
     * @param list
     */
    default void deleteAuthorization(List<Authorization> list){
        if(CollUtil.isEmpty(list)){
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            Authorization authorization = list.get(i);
            AuthorizationService authorizationService = AppContextUtil.getBean(AuthorizationService.class);
            authorizationService.deleteAuth(authorization.getId());
        }
    }

    default String getObjectName(Long objectId){
        return null;
    }

}
