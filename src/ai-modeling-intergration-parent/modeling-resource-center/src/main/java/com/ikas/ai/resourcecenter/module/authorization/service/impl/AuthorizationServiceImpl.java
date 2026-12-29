package com.ikas.ai.resourcecenter.module.authorization.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.KeyValue;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.BaseEnum;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.*;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.*;
import com.ikas.ai.resourcecenter.module.authorization.model.dto.*;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.*;
import com.ikas.ai.resourcecenter.module.authorization.service.AuthorizationService;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthDataProvider;
import com.ikas.ai.resourcecenter.module.authorization.strategy.AuthTagProvider;
import com.ikas.ai.resourcecenter.module.authorization.strategy.factory.AuthDataFactory;
import com.ikas.ai.resourcecenter.module.authorization.strategy.factory.AuthTagFactory;
import com.ikas.ai.resourcecenter.module.template.service.TemplateGroupRelationService;
import com.ikas.ai.utils.RemoteJsonResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.ikas.ai.resourcecenter.module.authorization.enums.AuthTagEnum.ORG;

/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表服务实现类
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Slf4j
@Service
@SuppressWarnings("all")
public class AuthorizationServiceImpl extends ServiceImpl<AuthorizationDao, Authorization> implements AuthorizationService {

    @Resource
    private AuthTagFactory authTagFactory;
    @Resource
    private AuthDataFactory authDataFactory;
    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private AuthorizationDetailDao authorizationDetailDao;
    @Resource
    private ObjectAuthorizationLogDao objectAuthorizationLogDao;
    @Resource
    private SysWorkGroupDao sysWorkGroupDao;
    @Resource
    private TemplateGroupRelationService templateGroupRelationService;
    @Resource
    private RemoteUserService remoteUserService;



    /**
     * 获取授权详情-模板，模型，数据集，组件
     * @param objectId
     * @return
     */
    @Override
    public AuthDetailVO getAuthDetailById(Long objectId) {
        AuthDetailVO authDetailVO = AuthDetailVO.builder().build();
        LambdaQueryWrapper<Authorization> queryWrapperLam = new LambdaQueryWrapper<>();
        queryWrapperLam.eq(Authorization::getObjectId, objectId);
        queryWrapperLam.eq(Authorization::getTenantId, LoginHelper.getTenantId());
        Authorization authorization = authorizationDao.selectOne(queryWrapperLam);
        if(authorization == null){
            return authDetailVO;
        }
        //是否为公共
        authDetailVO.setIsPublic(authorization.getIsPublic());
        //已选择授权记录
        SysUser sysUser = LoginHelper.getLoginUser();
        List<AuthorizationDetailVO> detailList = authorizationDetailDao.selectAuthorizationDetailList(authorization.getId(),sysUser.getTenantId());
        Map<String, List<AuthorizationDetailVO>> listMap = detailList.stream().collect(Collectors.groupingBy(AuthorizationDetailVO::getType));
        authDetailVO.setListMap(handle(listMap));
        return authDetailVO;
    }

    /**
     * 获取 API. FILE DIR STREAM授权接口详情
     * @param id
     * @param type
     * @return
     */
    @Override
    public AuthSetVO getDataAuthById(Long objectId, String type) {
        AuthDataProvider dataProvider = authDataFactory.get(type).orElseThrow(() -> new BusinessException("参数错误, 请检查"));

        AuthSetVO authDetailVO = AuthSetVO.builder().build();
        Authorization authorization = authorizationDao.selectDataAuthByObjectId(objectId);
        if(authorization == null){
            return authDetailVO;
        }
        Long authId = authorization.getId();
        //是否为公共
        authDetailVO.setIsPublic(authorization.getIsPublic());
        //已选择授权记录
        Map<String, List<AuthorizationDetailVO>> listMap = dataProvider.getDataAuthById(authId);
        authDetailVO.setListMap(handle(listMap));
        return authDetailVO;
    }

    //处理数据
    private Map<String, Set<KeyValue<String,Object>>> handle(Map<String, List<AuthorizationDetailVO>> listMap){
        if(CollUtil.isEmpty(listMap)){
            return Maps.newHashMap();
        }
        Map<String, Set<KeyValue<String,Object>>> result = new HashMap<>();
        for (Map.Entry<String, List<AuthorizationDetailVO>> entry: listMap.entrySet()) {
            String entryKey = entry.getKey();
            List<AuthorizationDetailVO> entryValue = entry.getValue();
            AuthTagEnum tagEnum = BaseEnum.of(AuthTagEnum.class, entryKey).get();
            switch (tagEnum){
                case ORG:
                    Set<KeyValue<String,Object>> orgSet = entryValue.stream().filter(item -> {
                        return item.getOrgId() != null && StringUtil.isNotBlank(item.getOrgName());
                    }).map(item -> {
                        KeyValue<String,Object> keyValue = new KeyValue(item.getOrgId(), item.getOrgName());
                        return keyValue;
                    }).collect(Collectors.toSet());
                    result.put(ORG.name().toLowerCase(), orgSet);
                    Set<KeyValue<String,Object>> userSet = entryValue.stream().filter(item -> {
                        return item.getUserId() != null && StringUtil.isNotBlank(item.getRealName());
                    }).map(item -> {
                        KeyValue<String,Object> keyValue = new KeyValue(item.getUserId(), item.getRealName());
                        return keyValue;
                    }).collect(Collectors.toSet());
                    result.put(AuthTagEnum.USER.name().toLowerCase(), userSet);
                    break;
                case ROLE:
                    Set<KeyValue<String,Object>> set = entryValue.stream().map(item -> {
                        KeyValue<String,Object> keyValue = new KeyValue(item.getRoleId(), item.getRoleName());
                        return keyValue;
                    }).collect(Collectors.toSet());
                    result.put(AuthTagEnum.ROLE.name().toLowerCase(), set);
                    break;
                case GROUP:
                    Set<KeyValue<String,Object>> groupSet = entryValue.stream().map(item -> {
                        KeyValue<String,Object> keyValue = new KeyValue(item.getGroupId(), item.getGroupName());
                        return keyValue;
                    }).collect(Collectors.toSet());
                    result.put(AuthTagEnum.GROUP.name().toLowerCase(), groupSet);
                    break;
            }
        }
        return result;
    }


    /**
     * 针对 组件 模型 模板  数据集等授权
     * @param dataAuthorizationReqDTO
     */
    @Override
    @Transactional
    public void setAuth(DataAuthorizationReqDTO dataAuthorizationReqDTO) {
        Set<Long> checkRelationList = new HashSet<>();
        Long tenantId = LoginHelper.getTenantId();
        //模型、组件、模板、数据集 主记录id
        Long objectId = dataAuthorizationReqDTO.getObjectId();
        Boolean isPublic = dataAuthorizationReqDTO.getIsPublic();
        String type = dataAuthorizationReqDTO.getType();
        AuthDataProvider dataProvider = authDataFactory.get(type.toUpperCase()).orElseThrow(() -> new BusinessException("参数错误, 请检查"));
        Long authorizationId = dataProvider.saveOrUpdateAuthorization(dataAuthorizationReqDTO);
        dataAuthorizationReqDTO.setId(authorizationId);
        StringBuilder authRange = new StringBuilder();
        if(!isPublic){
            //先检查是否存在数据，存在则删除，重新写入
            LambdaQueryWrapper<AuthorizationDetail> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(AuthorizationDetail::getAuthorizationId, authorizationId);
            lambdaQueryWrapper.eq(AuthorizationDetail::getTenantId, tenantId);
            authorizationDetailDao.delete(lambdaQueryWrapper);

            Set<AuthorizationCommonReqDTO> dtoSet = new HashSet<>();
            List<AuthorizationCommonReqDTO> list = dataAuthorizationReqDTO.getList();
            if(CollUtil.isNotEmpty(list)){
                Map<String, List<AuthorizationCommonReqDTO>> map = list.stream().collect(Collectors.groupingBy(AuthorizationCommonReqDTO::getType));
                for (Map.Entry<String, List<AuthorizationCommonReqDTO>> entry : map.entrySet()) {
                    List<AuthorizationCommonReqDTO> entryValue = entry.getValue();
                    String key = entry.getKey();
                    AuthTagProvider authTagProvider = authTagFactory.get(key.toUpperCase()).orElseThrow(() -> new BusinessException("授权参数错误, 请检查"));
                    authTagProvider.handleAuthTag(entryValue, dtoSet, authRange);
                }
                dtoSet.forEach(item -> {
                    String typeAuth = item.getType();
                    AuthorizationDetail authorizationDetail = AuthorizationDetail
                            .builder()
                            .authorizationId(dataAuthorizationReqDTO.getId())
                            .type(typeAuth)
                            .groupId(item.getGroupId() == null ? 0L : item.getGroupId())
                            .orgId(item.getOrgId() == null ? 0L : item.getOrgId())
                            .roleId(item.getRoleId() == null ? 0L : item.getRoleId())
                            .userId(item.getUserId() == null ? 0L : item.getUserId())
                            .tenantId(tenantId)
                            .build();
                    authorizationDetailDao.insert(authorizationDetail);
                    checkRelationList.add(authorizationDetail.getUserId());
                });
            } else {
                //删除授权记录及日志信息
                LambdaQueryWrapper<AuthorizationDetail> detailQuery = new LambdaQueryWrapper<>();
                detailQuery.eq(AuthorizationDetail::getAuthorizationId, authorizationId);
                authorizationDetailDao.delete(detailQuery);
                deleteAuth(objectId, authorizationId);
            }
        } else {
            authRange.append("公共;");
        }
        //记录授权日志信息
        String authLogStr = StringUtil.isBlank(authRange) ? "" : authRange.substring(0, authRange.lastIndexOf(";"));
        recordAuthLog(authorizationId, type, authLogStr, null, tenantId);
        checkObjectRelation(dataAuthorizationReqDTO.getType(),objectId,checkRelationList);
    }

    private void deleteAuth(Long objectId, Long id){
        LambdaQueryWrapper<Authorization> authQuery = new LambdaQueryWrapper<>();
        authQuery.eq(Authorization::getObjectId, objectId);
        authorizationDao.delete(authQuery);
        LambdaQueryWrapper<ObjectAuthorizationLog> authLogQuery = new LambdaQueryWrapper<>();
        authLogQuery.eq(ObjectAuthorizationLog::getAuthorizationId, id);
        objectAuthorizationLogDao.delete(authLogQuery);
    }

    private void checkObjectRelation(String type,Long objectId,Set<Long> checkMap) {
        switch (type){
            case "template":
                templateGroupRelationService.appendRelation(objectId,checkMap);
        }
    }


    /**
     * 此方法只针对 数据库，Api、文件、目录、数据流模块授权操作
     * @param dataAuthorizationReqDTO
     */
    @Override
    @Transactional
    public void setDataSourceAuth(DataAuthorizationReqDTO dataAuthorizationReqDTO) {
        Long tenantId = LoginHelper.getTenantId();
        Boolean isPublic = dataAuthorizationReqDTO.getIsPublic();
        Long objectId = dataAuthorizationReqDTO.getObjectId();
        String type = dataAuthorizationReqDTO.getType().toUpperCase();
        AuthDataProvider dataProvider = authDataFactory.get(type.toUpperCase()).orElseThrow(() -> new BusinessException("参数错误, 请检查"));
        log.info("=================>保存授权记录<=================");
        Long authorizationId = dataProvider.saveOrUpdateAuthorization(dataAuthorizationReqDTO);
        dataAuthorizationReqDTO.setId(authorizationId);
        StringBuilder authRange = new StringBuilder();
        if(!isPublic){
            log.info("=================>取消公共授权<=================");
            //删除已授权数据
            authorizationDao.deleteExist(dataAuthorizationReqDTO.getId(), tenantId, type.toUpperCase());
            List<AuthorizationCommonReqDTO> list = dataAuthorizationReqDTO.getList();
            if(CollUtil.isNotEmpty(list)){
                Set<AuthorizationCommonReqDTO> dtoSet = list.stream().collect(Collectors.toSet());
                Map<String, List<AuthorizationCommonReqDTO>> map = dtoSet.stream().collect(Collectors.groupingBy(AuthorizationCommonReqDTO::getType));
                for (Map.Entry<String, List<AuthorizationCommonReqDTO>> entry : map.entrySet()) {
                    //授权数据
                    List<AuthorizationCommonReqDTO> entryValue = entry.getValue();
                    String key = entry.getKey();
                    AuthTagProvider authTagProvider = authTagFactory.get(key.toUpperCase()).orElseThrow(() -> new BusinessException("授权参数错误, 请检查"));
                    authTagProvider.handleAuthTag(entryValue, dtoSet, authRange);
                }
                //插入明细数据
                dataProvider.insertAuthorizationDetail(dataAuthorizationReqDTO.getId(), dtoSet);
            } else {
                //删除授权记录及日志信息
                log.info("=================>删除授权记录<=================");
                authorizationDao.deleteExist(dataAuthorizationReqDTO.getId(), tenantId, type.toUpperCase());
                deleteAuth(objectId, authorizationId);
            }
        } else {
            log.info("=================>公共授权<=================");
            authRange.append("公共;");
        }
        //记录授权日志信息
        String authLogStr = StringUtil.isBlank(authRange) ? "" : authRange.substring(0, authRange.lastIndexOf(";"));
        recordAuthLog(dataAuthorizationReqDTO.getId(), type, authLogStr, null,tenantId);
    }

    /**
     * 记录授权日志
     * @param authId
     * @param type
     * @param authRange
     */
    private void recordAuthLog(Long authId, String type, String authRange,String databaseName, Long tenantId){
        ObjectAuthorizationLog log = new ObjectAuthorizationLog();
        log.setAuthorizationId(authId);
        log.setDatabaseName(databaseName);
        type = type.toUpperCase();
        log.setType(type);
        log.setAuthRange(authRange);
        log.setAuthTime(new Date());
        log.setTenantId(tenantId);
        objectAuthorizationLogDao.insert(log);
    }

    /**
     * 删除授权记录及明细数据
     * @param idList
     */
    @Override
    @Transactional
    public void removeAuthByIds(AuthTypeEnum authTypeEnum, List<Long> idList) {
        Long tenantId = LoginHelper.getTenantId();
        LambdaQueryWrapper<Authorization> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(Authorization::getTenantId, tenantId);
        queryWrapper.in(Authorization::getObjectId, idList);
        List<Authorization> list = authorizationDao.selectList(queryWrapper);
        if(CollUtil.isEmpty(list)){
            return;
        }
        AuthDataProvider dataProvider = authDataFactory.get(authTypeEnum.code()).orElseThrow(() -> new BusinessException("参数错误, 请检查"));
        dataProvider.deleteAuthorization(list);
    }

    //删除权限
    @Override
    public void deleteAuth(Long authId){
        authorizationDao.removeDetail(authId);
        authorizationDao.removeAuthorization(authId);
    }

    /**
     * 查询当前用户所拥有的对象集合
     * @param sysUser
     * @return
     */
    @Override
    public Map<AuthTypeEnum, Object> listMap(SysUser sysUser) {
        Map<AuthTypeEnum,Object> map = new HashMap<>();
        List<AuthorizationDB> list = authorizationDao.selectDataBaseByUser(sysUser);
        Map<String, List<AuthorizationDB>> listMap = list.stream().collect(Collectors.groupingBy(AuthorizationDB::getDatabaseName));
        List<DataBaseAuthorizationVO> databases = listMap.entrySet().stream().map(entry -> {
            String key = entry.getKey();
            List<AuthorizationDB> tablesList = entry.getValue();
            //List<String> tableList = tablesList.stream().map(AuthorizationTables::getTableName).collect(Collectors.toList());
            DataBaseAuthorizationVO authorizationVO = DataBaseAuthorizationVO
                    .builder()
                    .objectId(tablesList.get(0).getAuthorizationId())
                    .databaseName(key)
                    //.tableList(tableList)
                    .build();
            return authorizationVO;
        }).collect(Collectors.toList());
        map.put(AuthTypeEnum.JDBC, databases);

        List<ModelAuthorizationVO> models = authorizationDao.selectModelByUser(sysUser);
        map.put(AuthTypeEnum.MODEL, models);

        List<ComponentAuthorizationVO> components = authorizationDao.selectComponentByUser(sysUser);
        map.put(AuthTypeEnum.COMPONENT, components);

        List<TemplateAuthorizationVO> templates = authorizationDao.selectTemplateByUser(sysUser);
        map.put(AuthTypeEnum.TEMPLATE, templates);

        List<DataSetAuthorizationVO> datasets = authorizationDao.selectDataSetByUser(sysUser);
        map.put(AuthTypeEnum.DATASET, datasets);
        return map;
    }

    /**
     * 获取授权范围信息
     * @param objectId 业务id
     * @param type 业务类型
     * @return string
     */
    @Override
    public String getAuthScope(Long objectId, String type) {
        //获取授权信息
        Authorization authInfo = getByObjIdAndType(objectId, type, null);
        if (authInfo == null) {
            return null;
        }
        Boolean isPublic = authInfo.getIsPublic();
        if (Boolean.TRUE.equals(isPublic)) {
            return "公共";
        }
        return getAuthScopeFromDetail(authInfo.getId(), type);
    }

    /**
     * 从授权明细表获取授权范围信息
     * @param authId auth of id
     */
    private String getAuthScopeFromDetail(Long authId, String type) {
        //1.获取授权明细对象列表
        List<AuthorizationDetailVO> authDetail = getAuthDetailByType(authId, type);
        //2.从authDetail中获取userIds,roleIds,groupIds
        Map<String, List<Long>> remoteMap = getVoNeedIdsFromDetail(authDetail);
        //3.远程调用，获取用户，角色，工作组名称信息
        JSONObject authOfNameInfo = remoteUserService.getAuthOfNameInfo(remoteMap.get("userIds"),
                remoteMap.get("roleIds"),
                remoteMap.get("groupIds"));
        log.info(String.format("远程调用getAuthOfNameInfo结果：%s", authOfNameInfo));
        //4.拼接名称返回
        return analyzeRemoteAuthNameInfo(authOfNameInfo);
    }

    /**
     * 解析远程返回结果
     * @param authOfNameInfo 远程返回结果
     * @return
     */
    private String analyzeRemoteAuthNameInfo(JSONObject authOfNameInfo) {
        Map<String, List<String>> dataMap = RemoteJsonResult.handle(authOfNameInfo, Map.class);
        if (ObjectUtils.isEmpty(dataMap)) {
            return null;
        }
        List<String> scopeList = new ArrayList<>();
        scopeList.addAll(dataMap.get("roleIds"));
        scopeList.addAll(dataMap.get("groupIds"));
        scopeList.addAll(dataMap.get("userIds"));
        return scopeList.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    /**
     * 从authDetail中获取userIds,roleIds,groupIds
     * @param authDetail 授权明细对象列表
     */
    private Map<String, List<Long>> getVoNeedIdsFromDetail(List<AuthorizationDetailVO> authDetail) {
        Map<String, List<Long>> remoteMap = new HashMap<>();
        List<Long> userIds = new ArrayList<>();
        List<Long> roleIds = new ArrayList<>();
        List<Long> groupIds = new ArrayList<>();
        authDetail.forEach(detail -> {
            Long userId = detail.getUserId();
            Long roleId = detail.getRoleId();
            Long groupId = detail.getGroupId();
            String key = detail.getType();
            AuthTagEnum tagEnum = BaseEnum.of(AuthTagEnum.class, key).get();
            switch (tagEnum){
                case ORG:
                    if (userId!=null && userId!=0L) {
                        userIds.add(detail.getUserId());
                    }
                    break;
                case ROLE:
                    if (roleId!=null && roleId!=0L) {
                        roleIds.add(detail.getRoleId());
                    }
                    break;
                case GROUP:
                    if (groupId!=null && groupId!=0L) {
                        groupIds.add(detail.getGroupId());
                    }
                    break;
            }
        });
        remoteMap.put("userIds", userIds);
        remoteMap.put("roleIds", roleIds);
        remoteMap.put("groupIds", groupIds);
        return remoteMap;
    }


    /**
     * 根据objectId和type获取授权信息
     * @param objectId 业务id
     * @param type 业务类型
     * @param tenantId 租户id
     * @return authorization
     */
    private Authorization getByObjIdAndType(Long objectId, String type, Long tenantId) {
        LambdaQueryWrapper<Authorization> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Authorization::getObjectId, objectId);
        queryWrapper.eq(Authorization::getType, type);
        queryWrapper.eq(Objects.nonNull(tenantId), Authorization::getTenantId, tenantId);
        return this.getOne(queryWrapper);
    }

    /**
     * 根据type类型获取授权明细
     * @param authId 业务id
     * @param type 业务类型
     * @return authorization
     */
    private List<AuthorizationDetailVO> getAuthDetailByType(Long authId, String type) {
        AuthDataProvider dataProvider = authDataFactory.get(type.toUpperCase()).orElseThrow(() -> new BusinessException("参数错误, 请检查"));
        List<AuthorizationDetailVO> detailList = dataProvider.getAuthDetailByType(authId);
        return detailList;
    }


}

