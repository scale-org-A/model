package com.ikas.ai.resourcecenter.module.datasource.service;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ikas.ai.common.feign.RemoteUserService;
import com.ikas.ai.common.miniIO.constants.HttpStatus;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.authorization.dao.AuthorizationDao;
import com.ikas.ai.resourcecenter.module.authorization.enums.AuthTypeEnum;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.dataset.dao.DataSetDAO;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSet;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.workgroup.dao.SysWorkGroupDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限检查服务
 */
@Slf4j
@Service
public class PermissionCheckService {

    @Resource
    private SysWorkGroupDao sysWorkGroupDao;
    @Resource
    private RemoteUserService remoteUserService;
    @Resource
    private AuthorizationDao authorizationDao;
    @Resource
    private DataSetDAO dataSetDAO;
    @Resource
    private DataSourceDAO dataSourceDAO;

    /**
     * 检查当前用户是否有查看权限
     * @param objectId
     */
    public Boolean checkPermission(Long objectId, AuthTypeEnum typeEnum){
        SysUser sysUser = LoginHelper.getLoginUser();
        List<WorkGroup> userGroupList = sysWorkGroupDao.getUserGroupList(sysUser.getId());
        List<Long> groupIdList = null;
        List<Long> roleIdList = null;
        if(CollUtil.isNotEmpty(userGroupList)){
            groupIdList = userGroupList.stream().map(WorkGroup::getId).collect(Collectors.toList());
        }
        JSONObject jsonObject = remoteUserService.getRoleListByUserId(sysUser.getId());
        JSONArray data = jsonObject.getJSONArray("data");
        if(data != null && !data.isEmpty()){
            List<SysRole> sysRoles = data.toJavaList(SysRole.class);
            if(CollUtil.isNotEmpty(sysRoles)){
                roleIdList = sysRoles.stream().map(SysRole::getId).collect(Collectors.toList());
            }
        }
        Long dataNum = null;
        //检查创建人是否是本人
        switch (typeEnum){
            case TEMPLATE:
            case COMPONENT:
            case MODEL:
            case DATASET:
                LambdaQueryWrapper<DataSet> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(DataSet::getCreateBy, sysUser.getUserName());
                queryWrapper.eq(DataSet::getTenantId, sysUser.getTenantId());
                queryWrapper.eq(DataSet::getId, objectId);
                dataNum = dataSetDAO.selectCount(queryWrapper);
                break;
            case JDBC:
            case STREAM:
            case DIR:
            case FILE:
            case API:
                LambdaQueryWrapper<DataSource> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(DataSource::getCreateBy, sysUser.getUserName());
                lambdaQueryWrapper.eq(DataSource::getTenantId, sysUser.getTenantId());
                lambdaQueryWrapper.eq(DataSource::getId, objectId);
                dataNum = dataSourceDAO.selectCount(lambdaQueryWrapper);
                break;
        }
        if(dataNum != null && dataNum.intValue() > 0){
            return true;
        }
        //检查授权信息
        List<Authorization> list = authorizationDao.selectMyAuthorizationList(typeEnum.code(), objectId, sysUser, groupIdList, roleIdList);
        if(CollUtil.isEmpty(list)){
           return false;
        }
        return true;
    }
}
