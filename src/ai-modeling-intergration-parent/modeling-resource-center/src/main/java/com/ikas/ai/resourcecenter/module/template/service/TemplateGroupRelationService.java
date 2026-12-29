package com.ikas.ai.resourcecenter.module.template.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateDao;
import com.ikas.ai.resourcecenter.module.template.dao.TemplateGroupRelationDao;
import com.ikas.ai.resourcecenter.module.template.model.Template;
import com.ikas.ai.resourcecenter.module.template.model.TemplateGroupRelation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TemplateGroupRelationService extends ServiceImpl<TemplateGroupRelationDao, TemplateGroupRelation> {

    @Autowired
    TemplateDao templateDao;

    public void saveAsRootGroup(Long templateId){
        save(new TemplateGroupRelation().setTemplateId(templateId).setTemplateGroupId(0l));
    }

    public void saveANewGroupRelation(Long templateId,Long templateGroupId){
        TemplateGroupRelation byId = getById(templateGroupId);
        if (byId!=null&&!byId.getCreateBy().equals(LoginHelper.getLoginUser().getUserName()) && !byId.getTenantId().equals(LoginHelper.getLoginUser().getTenantId())) throw new BusinessException("该文件夹不属于当前用户");
        save(new TemplateGroupRelation().setTemplateId(templateId).setTemplateGroupId(templateGroupId));
    }

    public List<Long> getTemplateIdsByGroupId(Long templateGroupId){
        return list(
                new LambdaQueryWrapper<TemplateGroupRelation>()
                        .eq(TemplateGroupRelation :: getTemplateGroupId,templateGroupId)
                        .eq(TemplateGroupRelation :: getCreateBy, LoginHelper.getLoginUser().getUserName())
                        .eq(TemplateGroupRelation :: getTenantId, LoginHelper.getLoginUser().getTenantId())
        )
                .stream().map(TemplateGroupRelation :: getTemplateId)
                .collect(Collectors.toList());
    }

    public List<Long> getTemplateIdsByGroupIds(List<Long> templateGroupIds){
        ArrayList<Long> ids = new ArrayList<>();
        for (Long groupId : templateGroupIds) {
            List<Long> templateIdsByGroupId = getTemplateIdsByGroupId(groupId);
            ids.addAll(templateIdsByGroupId);
        }
        return ids;
    }

    public List<Template> getTemplatesByGroupIds(List<Long> templateGroupIds){
        List<Long> templateIdsByGroupIds = getTemplateIdsByGroupIds(templateGroupIds);
        return templateDao.selectList(
                new LambdaQueryWrapper<Template>().in(Template :: getId,templateIdsByGroupIds)
        );
    }

    public boolean checkContainAuthorization(List<Long> deleteGroupIds){
        List<Long> templateIds = list(
                new LambdaQueryWrapper<TemplateGroupRelation>()
                        .in(TemplateGroupRelation::getTemplateGroupId, deleteGroupIds)
        ).stream()
                .map(TemplateGroupRelation::getTemplateId)
                .collect(Collectors.toList());
        if (templateIds.size() == 0) return false;
        return templateDao.selectCount(
                new LambdaQueryWrapper<Template>()
                        .in(Template :: getId,templateIds)
                        .and(
                                qw -> qw.ne(Template :: getCreateBy,LoginHelper.getLoginUser().getUserName())
                                        .ne(Template :: getTenantId,LoginHelper.getLoginUser().getTenantId())
                        )
        )!=0;
    }

    public boolean changeTemplateBelong(Long templateId,Long templateGroupId){
        TemplateGroupRelation templateGroupRelation = new TemplateGroupRelation()
                .setTemplateGroupId(templateGroupId)
                .setTemplateId(templateId);
        if(
                count(
                        new LambdaQueryWrapper<TemplateGroupRelation>()
                                .eq(TemplateGroupRelation::getTemplateId,templateId)
                                .eq(TemplateGroupRelation::getCreateBy,LoginHelper.getLoginUser().getUserName())
                                .eq(TemplateGroupRelation::getTenantId,LoginHelper.getLoginUser().getTenantId())
                ) != 0
        ) {
            TemplateGroupRelation one = getOne(
                    new LambdaQueryWrapper<TemplateGroupRelation>()
                            .eq(TemplateGroupRelation::getTemplateId, templateId)
                            .eq(TemplateGroupRelation::getCreateBy, LoginHelper.getLoginUser().getUserName())
                            .eq(TemplateGroupRelation::getTenantId, LoginHelper.getLoginUser().getTenantId())
            );
            one.setTemplateGroupId(templateGroupId).setTemplateId(templateId);
            return updateById(one);
        }
        else return save(templateGroupRelation);
    }

    public List<Long> getTemplateGroupIdsByTemplateIds(List<Long> templateIds){
        return list(
                new LambdaQueryWrapper<TemplateGroupRelation>()
                        .in(TemplateGroupRelation :: getTemplateId,templateIds)
        ).stream()
                .map(TemplateGroupRelation :: getTemplateGroupId)
                .collect(Collectors.toList());
    }

    @Autowired
    RemoteUserService remoteUserService;

    public void appendRelation(Long objectId, Set<Long> checkRelationSet){
        // 先清除除当前用户外的在relation表中的所有数据，然后在后续操作中重新添加权限数据
        String username = LoginHelper.getUsername();
        Long currTenantId = LoginHelper.getTenantId();
        QueryWrapper<TemplateGroupRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.ne("create_by", username);
        queryWrapper.eq("template_id", objectId);
        queryWrapper.eq("tenant_id", currTenantId);
        remove(queryWrapper);
        // 然后再新增，如果checkRelationSet为空，则相当于清除除创建人以外的所有授权
        JSONObject jsonObject = remoteUserService.nameMap(checkRelationSet);
        JSONObject jsonObject1 = remoteUserService.tenantIdMap(checkRelationSet);
        for (Long userId:checkRelationSet) {
            if (jsonObject.getJSONObject("data").getString(String.valueOf(userId))!=null){
                String userName = jsonObject.getJSONObject("data").getString(String.valueOf(userId));
                Long tenantId = jsonObject1.getJSONObject("data").getLong(String.valueOf(userId));
                TemplateGroupRelation t = new TemplateGroupRelation();
                t.setTemplateGroupId(0L);
                t.setTemplateId(objectId);
                t.setTenantId(tenantId);
                t.setCreateTime(new Date());
                t.setCreateBy(userName);
                t.setUpdateTime(new Date());
                t.setUpdateBy(userName);
                save(t);
            }
        }

    }
}
