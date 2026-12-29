package com.ikas.ai.auth.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.auth.dao.SysRoleDao;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.auth.service.SysRoleService;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.enums.SystemType;
import com.ikas.ai.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统角色管理服务类
 * @author dbh
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleDao, SysRole> implements SysRoleService {

    @Resource
    private SysRoleDao sysRoleDAO;

    @Override
    public List<SysRole> pageQuery(String name) {
        String userName = LoginHelper.getUsername();
        Long userId = LoginHelper.getUserId();
        Long tenantId = LoginHelper.getTenantId();
        if(LoginHelper.isTenantAdmin()){
            return sysRoleDAO.getRolesByUserId(name, userId, null , tenantId, true);
        }else{
            return sysRoleDAO.getRolesByUserId(name, userId, userName , tenantId , false);
        }
    }


    /**
     * 获取角色信息
     * @param name
     * @param remark
     * @return
     */
    @Override
    public List<SysRole> getRoles(Long tenantId, String name, String remark) {
        List<SysRole> roles = sysRoleDAO.getRoles(tenantId, name, remark);
        if(LoginHelper.isAdmin()){
            return roles.stream().filter(item-> UserConstants.SYS_SUPER_ROLE_KEY.equals(item.getPermission())).collect(Collectors.toList());
        }
        if(LoginHelper.isTenantAdmin()){
            return roles.stream().filter(item-> !UserConstants.SYS_SUPER_ROLE_KEY.equals(item.getPermission())).collect(Collectors.toList());
        }
        return roles.stream().filter(item-> !UserConstants.SYS_SUPER_ROLE_KEY.equals(item.getPermission()) && !UserConstants.SYS_TENANT_ROLE_KEY.equals(item.getPermission())).collect(Collectors.toList());
    }

    @Override
    public List<SysRole> selectRoleList(Long tenantId) {
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getTenantId, tenantId);
        List<SysRole> roles = sysRoleDAO.selectList(queryWrapper);
        return roles;
    }



    /**
     * 根据角色ID获取角色
     * @param id
     * @return
     */
    @Override
    public SysRole getRoleById(Long tenantId, Long id) {
        return sysRoleDAO.getRole(tenantId , id);
    }

    /**
     * 增加角色
     *
     * @param sysRole
     * @return
     */
    @Override
    public int addRole(SysRole sysRole) {
        SysRole tmp = sysRoleDAO.getRoleByName(sysRole.getTenantId(), sysRole.getName());
        if (tmp != null) {
            throw new RuntimeException("用户角色已经存在");
        }
        sysRole.setPermission(StringUtil.getFirstLetter(sysRole.getName()));
        sysRole.setType(SystemType.CUSTOM.value());
        return sysRoleDAO.insert(sysRole);
    }

    /**
     * 修改角色
     * @param sysRole
     * @return
     */
    @Override
    public int updateRole(SysRole sysRole) {
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getTenantId , sysRole.getTenantId());
        queryWrapper.eq(SysRole::getId , sysRole.getId());
        SysRole role = sysRoleDAO.selectOne(queryWrapper);
        Assert.notNull(role,"数据不存在");
        if (UserConstants.SYS_SUPER_ROLE_KEY.equals(role.getPermission())) {
            throw new BusinessException("系统内置角色禁止操作");
        }
        role.setName(sysRole.getName());
        if(StringUtil.isBlank(sysRole.getName()) && !UserConstants.SYS_SUPER_ROLE_KEY.equals(role.getPermission())){
            role.setPermission(StringUtil.getFirstLetter(sysRole.getName()));
        }
        role.setRemark(sysRole.getRemark());
        return sysRoleDAO.updateById(role);
    }

    /**
     * 删除角色
     * @param id
     * @return
     */
    @Override
    @Transactional
    public int deleteRole(Long id, Long tenantId) {
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getId, id);
        queryWrapper.eq(SysRole::getTenantId, tenantId);
        SysRole sysRole = getOne(queryWrapper);
        Assert.notNull(sysRole,"非法操作");
        if (UserConstants.SYS_SUPER_ROLE_KEY.equals(sysRole.getPermission())) {
            throw new BusinessException("系统管理员角色禁止删除");
        }
        // 删除角色以及角色关联的权限信息、角色关联的用户表信息
        int i = sysRoleDAO.deleteRole(tenantId, id);
        return i;
    }

    /**
     * 批量删除角色
     * @param ids
     */
    @Override
    @Transactional
    public void deleteRoles(List<Long> ids, Long tenantId) {
        ids.forEach(roleId -> {
            deleteRole(roleId, tenantId);
            //删除授权关系
            sysRoleDAO.deleteAuth(roleId, tenantId);
        });
    }

    /**
     * 解除用户和角色之间的关系
     * @param roleId
     * @param userIds
     */
    @Override
    public void unAuth(Long roleId, List<Long> userIds, Long tenantId) {
        sysRoleDAO.unAuth(roleId,userIds, tenantId);
    }

    @Override
    public void setUserRole(Long roleId, List<Long> userIds, Long tenantId) {
        //先删除数据再新增数据，防止重复数据生成
        unAuth(roleId,userIds, tenantId);
        sysRoleDAO.setUserRole(roleId,userIds, tenantId);
    }

    /**
     * 根据用户id获取角色列表
     * @param userId
     * @return
     */
    @Override
    public List<SysRole> getRoleListByUserId(Long tenantId,Long userId) {
        List<SysRole> list = sysRoleDAO.getRoleListById(tenantId, userId);
        return list;
    }
}
