package com.ikas.ai.resourcecenter.module.modelmarket.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.resourcecenter.module.modelmarket.dao.ModelDao;
import com.ikas.ai.resourcecenter.module.modelmarket.model.Model;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelType;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelTypeRelation;
import com.ikas.ai.resourcecenter.module.modelmarket.model.dto.AuthorizeModelDTO;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Classname ModelService
 * @Version 1.0.0
 * @Date 2023/7/4 16:00
 * @Created by chen.junhong
 */
@Service
@Slf4j
public class ModelService extends ServiceImpl<ModelDao, Model> {

    @Autowired
    private ModelTypeService modelTypeService;
    @Autowired
    private ModelTypeRelationService modelTypeRelationService;
    @Resource
    private SysWorkGroupDao workGroupMapper;







    /**
     * 获取登录用户的model 列表
     * @return
     */
    public List<Model> getModelList(){
        SysUser loginUser = LoginHelper.getLoginUser();
        Long tenantId = loginUser.getTenantId();
        String userName = loginUser.getUserName();

        //工作组有状态，需要在后面就行过滤
        List<WorkGroup> userGroupList = workGroupMapper.getUserGroupList(loginUser.getId());
        List<Long> userEnableWorkGroupIds = new ArrayList<>();
        Set<Long> filterWorkGroupSet = new HashSet<>();
        for (WorkGroup workGroup : userGroupList){
            if (workGroup.getStatus()==1){
                userEnableWorkGroupIds.add(workGroup.getId());
            }
            if (workGroup.getStatus()==0){
                filterWorkGroupSet.add(workGroup.getId());
            }
        }

        //查询授权的model id
        List<AuthorizeModelDTO> authModelListTemp = modelTypeRelationService.getBaseMapper().getAuthorizeModelInfo(loginUser, userEnableWorkGroupIds);
        //过滤未启用的工作组
        List<AuthorizeModelDTO> authModelList = new ArrayList<>();
        for (AuthorizeModelDTO authorizeModelDTO : authModelListTemp){
            if (!filterWorkGroupSet.contains(authorizeModelDTO.getGroupId())) {
                authModelList.add(authorizeModelDTO);
            }
        }

        Set<Long> authModelIdSet = new HashSet<>();
        Map<Long, Date> modelIdCreateTimeMap = new HashMap<>();
        for (AuthorizeModelDTO authorizeModelDTO : authModelList){
            authModelIdSet.add(authorizeModelDTO.getModelId());
            modelIdCreateTimeMap.put(authorizeModelDTO.getModelId(), authorizeModelDTO.getCreateTime());
        }

        //查询已有的ModelTypeRelation 模型信息
        List<ModelTypeRelation> modelTypeRelationList = modelTypeRelationService.list(Wrappers.<ModelTypeRelation>lambdaQuery().eq(ModelTypeRelation::getTenantId, tenantId)
                .eq(ModelTypeRelation::getCreateBy, userName));
        Set<Long> hasModelSet = new HashSet<>();
        for (ModelTypeRelation modelTypeRelation : modelTypeRelationList){
            hasModelSet.add(modelTypeRelation.getModelId());
        }

        //查询parent为0的类型节点
        //判断用户是否有分类的根目录
        ModelType modelType = modelTypeService.getUserRootModelType();

        //求差集，设置默认 模型类型，保存数据库
        List<Long> needSaveModelTypeList = (List<Long>) CollectionUtils.subtract(authModelIdSet, hasModelSet);
        if (CollectionUtils.isNotEmpty(needSaveModelTypeList)){
            List<ModelTypeRelation> insertList = new ArrayList<>(needSaveModelTypeList.size());
            for (Long modelId : needSaveModelTypeList){
                insertList.add(ModelTypeRelation.builder()
                        .id(IdWorker.getId())
                        .modelId(modelId)
                        .createTime(modelIdCreateTimeMap.get(modelId))
                        .parentModelTypeId(modelType.getParentId())
                        .modelTypeId(modelType.getId())
                        .tenantId(loginUser.getTenantId())
                        .createBy(loginUser.getUserName())
                        .updateBy(loginUser.getUserName())
                        .updateTime(new Date())
                        .build());
            }
            modelTypeRelationService.getBaseMapper().insertOrUpdate(insertList);
        }

        List<Model> allList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(authModelList)){
            allList.addAll(baseMapper.selectAuthList(authModelList, tenantId, userName));
        }
        List<Model> userDefineList = baseMapper.selectUserDefineList(tenantId, userName);
        if (CollectionUtils.isNotEmpty(userDefineList)){
            allList.addAll(userDefineList);
        }

        allList.stream().sorted(Comparator.comparing(Model::getCreateTime).reversed());
        return allList;
    }


}
