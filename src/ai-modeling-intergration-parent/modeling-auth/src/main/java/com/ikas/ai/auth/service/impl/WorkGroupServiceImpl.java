package com.ikas.ai.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.SysDepartDao;
import com.ikas.ai.auth.dao.SysUserDao;
import com.ikas.ai.auth.dao.WorkGroupDao;
import com.ikas.ai.auth.dao.WorkGroupUserDao;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.dto.UserGroupDTO;
import com.ikas.ai.auth.model.dto.WorkGroupAddDTO;
import com.ikas.ai.auth.model.dto.WorkGroupUpdateDTO;
import com.ikas.ai.auth.model.vo.WorkGroupDetailVO;
import com.ikas.ai.auth.service.WorkGroupService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.WorkGroup;
import com.ikas.ai.common.model.WorkGroupUser;
import com.ikas.ai.common.redis.utils.JedisUtil;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 工作组表(WorkGroup)表服务实现类
 *
 * @author makejava
 * @since 2023-07-04 17:15:45
 */
@Service
public class WorkGroupServiceImpl extends ServiceImpl<WorkGroupDao, WorkGroup> implements WorkGroupService {

    @Resource
    private WorkGroupDao workGroupDao;
    @Resource
    private WorkGroupUserDao workGroupUserDao;
    @Resource
    private SysDepartDao sysDepartDao;
    @Resource
    private SysUserDao sysUserDao;

    @Override
    public List<WorkGroup> pageQuery(WorkGroup workGroup) {
        LambdaQueryWrapper<WorkGroup> queryWrapper = new LambdaQueryWrapper<>();
        if(!LoginHelper.isTenantAdmin()){
            queryWrapper.eq(WorkGroup::getCreateBy, LoginHelper.getLoginUser().getUserName());
        }
        queryWrapper.eq(WorkGroup::getTenantId, LoginHelper.getTenantId());
        queryWrapper.like(StringUtil.isNotBlank(workGroup.getName()), WorkGroup::getName,workGroup.getName());
        queryWrapper.like(StringUtil.isNotBlank(workGroup.getCode()), WorkGroup::getCode,workGroup.getCode());
        queryWrapper.orderByDesc(WorkGroup::getCreateTime);
        List<WorkGroup> list = list(queryWrapper);
        list.forEach(item -> {
            LambdaQueryWrapper<SysDepart> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(SysDepart::getOrgCode, item.getOrgCode());
            lambdaQueryWrapper.eq(SysDepart::getTenantId, LoginHelper.getTenantId());
            SysDepart sysDepart = sysDepartDao.selectOne(lambdaQueryWrapper);
            item.setOrgName(sysDepart !=null ? sysDepart.getDepartName() : "-");
        });
        return list;
    }


    @Override
    public void isActive(WorkGroup workGroup) {
        workGroupDao.updateById(workGroup);
    }

    @Override
    public WorkGroupDetailVO getWorkGroupById(Serializable id) {
        WorkGroupDetailVO workGroupDetailVO = WorkGroupDetailVO.builder().build();
        WorkGroup workGroup = getById(id);
        Assert.notNull(workGroup,"数据不存在");
        BeanUtil.copyProperties(workGroup,workGroupDetailVO);
        List<WorkGroupUser> list = workGroupUserDao.selectByWorkGroupId(workGroup.getId());
        workGroupDetailVO.setList(list);
        return workGroupDetailVO;
    }

    @Override
    public List<WorkGroup> selectAll(Long tenantId) {
        LambdaQueryWrapper<WorkGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkGroup::getStatus, GlobalConstants.STATUS_1);
        queryWrapper.eq(WorkGroup::getTenantId,tenantId);
        List<WorkGroup> workGroups = workGroupDao.selectList(queryWrapper);
        return workGroups;
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void removeGroupByIds(List<Long> idList) {
        removeByIds(idList);
        //删除授权表数据
        idList.forEach(groupId -> {
            clearUserGroup(groupId);
            workGroupDao.deleteAuth(groupId, LoginHelper.getTenantId());
        });
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void saveWorkGroup(WorkGroupAddDTO workGroupAddDTO) {
        WorkGroup workGroup = WorkGroup.builder().build();
        BeanUtil.copyProperties(workGroupAddDTO, workGroup);
        if(!CollectionUtil.isEmpty(workGroupAddDTO.getManagerUserNames())) {
            workGroup.setManager(workGroupAddDTO.getManagerUserNames().stream().collect(Collectors.joining(",")));
        }
        if(!CollectionUtil.isEmpty(workGroupAddDTO.getManagerRealNames())) {
            workGroup.setManagerCN(workGroupAddDTO.getManagerRealNames().stream().collect(Collectors.joining(",")));
        }
        if(!CollectionUtil.isEmpty(workGroupAddDTO.getManagerTels())) {
            workGroup.setManagerTel(workGroupAddDTO.getManagerTels().stream().collect(Collectors.joining(",")));
        }
        workGroup.setStatus(GlobalConstants.STATUS_1);
        workGroup.setCode(UUID.randomUUID().toString());
        workGroupDao.insert(workGroup);

        List<WorkGroupUser> list = workGroupAddDTO.getList();
        if(!CollectionUtil.isEmpty(list)){
            Long groupId = workGroup.getId();
            saveWorkGroupUser(list, groupId, workGroupAddDTO.getTenantId());
        }
    }

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void updateWorkGroupById(WorkGroupUpdateDTO workGroupUpdateDTO) {
        WorkGroup workGroup = getById(workGroupUpdateDTO.getId());
        BeanUtil.copyProperties(workGroupUpdateDTO, workGroup, "status");
        List<String> managerUserNames = workGroupUpdateDTO.getManagerUserNames();
        if(CollUtil.isNotEmpty(managerUserNames)) {
            workGroup.setManager(managerUserNames.stream().collect(Collectors.joining(",")));
        }
        List<String> managerRealNames = workGroupUpdateDTO.getManagerRealNames();
        if(CollUtil.isNotEmpty(managerRealNames)) {
            workGroup.setManagerCN(managerRealNames.stream().collect(Collectors.joining(",")));
        }
        List<String> managerTels = workGroupUpdateDTO.getManagerTels();
        if(CollUtil.isNotEmpty(managerTels)) {
            workGroup.setManagerTel(managerTels.stream().collect(Collectors.joining(",")));
        }
        updateById(workGroup);
        //先删除
        workGroupUserDao.deleteUsersByGroupId(workGroupUpdateDTO.getId());

        List<WorkGroupUser> list = workGroupUpdateDTO.getList();
        if(CollUtil.isNotEmpty(list)){
            Long groupId = workGroup.getId();
            saveWorkGroupUser(list, groupId, workGroupUpdateDTO.getTenantId());
        }
    }

    //保存工作组成员
    private void saveWorkGroupUser(List<WorkGroupUser> list, Long groupId, Long tenantId){
        list.forEach(item ->
            item.setId(IdUtil.getSnowflakeNextId()).setTenantId(tenantId).setWorkGroupId(groupId)
                    .setUserId(item.getUserId()).setUserName(item.getUserName())
                    .setRealName(item.getRealName())
        );
        workGroupUserDao.insertBatch(list);
    }

    /**
     * 设置部门用户之间的关系
     * @param userGroupDTO
     */
    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void setGroupUser(UserGroupDTO userGroupDTO) {
        Long groupId = userGroupDTO.getGroupId();
        WorkGroup workGroup = workGroupDao.selectById(groupId);
        Assert.notNull(workGroup, "工作组记录不存在");
        //清除工作组所关联用户的缓存信息
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getGroupId, groupId);
        List<SysUser> userList = sysUserDao.selectList(queryWrapper);
        //清除工作组用户之间的关系
        clearUserGroup(groupId);
        List<WorkGroupUser> list = null;
        List<Long> userIds = userGroupDTO.getUserIds();
        if(!CollectionUtil.isEmpty(userIds)){
            //新建
            list = userIds.stream().map(userId -> {
                SysUser sysUser = sysUserDao.selectById(userId);
                Assert.notNull(sysUser, "用户记录不存在");
                sysUser.setGroupId(groupId);
                sysUserDao.updateById(sysUser);
                WorkGroupUser groupUser = WorkGroupUser.builder().userId(userId).userName(sysUser.getUserName()).realName(sysUser.getRealName()).workGroupId(groupId).build();
                return groupUser;
            }).collect(Collectors.toList());
            saveWorkGroupUser(list, groupId, LoginHelper.getTenantId());
        }
        List<SysUser> users = userGroupDTO.getUsers();
        if(!CollectionUtil.isEmpty(users)){
            //新建
            list = users.stream().map(user -> {
                user.setGroupId(groupId);
                sysUserDao.updateById(user);
                WorkGroupUser groupUser = WorkGroupUser.builder().userId(user.getId()).userName(user.getUserName()).realName(user.getRealName()).workGroupId(groupId).build();
                return groupUser;
            }).collect(Collectors.toList());
            saveWorkGroupUser(list, groupId, LoginHelper.getTenantId());
        }
    }

    private void clearUserGroup(Long groupId){
        workGroupDao.delUserGroup(groupId);
        sysUserDao.setUserGroupIdNULL(groupId);
    }

    @Override
    public List<WorkGroupUser> getUserListByGroupId(Long id) {
        LambdaQueryWrapper<WorkGroupUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkGroupUser::getWorkGroupId, id);
        List<WorkGroupUser> list = workGroupUserDao.selectList(queryWrapper);
        return list;
    }


}

