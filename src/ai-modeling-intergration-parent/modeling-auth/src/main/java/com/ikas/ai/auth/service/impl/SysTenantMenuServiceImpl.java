package com.ikas.ai.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.ikas.ai.auth.dao.*;
import com.ikas.ai.auth.model.*;
import com.ikas.ai.auth.model.dto.SysTenantMenuAuthDTO;
import com.ikas.ai.auth.service.SysTenantMenuService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysRoleMenu;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.enums.SystemType;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 租户菜单表(SysTenantMenu)表服务实现类
 * @author makejava
 * @since 2023-06-26 17:49:19
 */
@Service
@SuppressWarnings("all")
public class SysTenantMenuServiceImpl extends ServiceImpl<SysTenantMenuDao, SysTenantMenu> implements SysTenantMenuService {

    @Resource
    private SysTenantMenuDao sysTenantMenuDao;
    @Resource
    private SysTenantDao sysTenantDao;
    @Resource
    private SysRoleDao sysRoleDao;
    @Resource
    private SysUserRoleDao sysUserRoleDao;
    @Resource
    private SysRoleMenuDao sysRoleMenuDao;
    @Resource
    private SysUserDao sysUserDao;


    /**
     * 给租户授权菜单
     * @param sysTenantMenuAuthDTO
     */
    @Override
    public void menuAuth(SysTenantMenuAuthDTO sysTenantMenuAuthDTO) {
        Long tenantId = sysTenantMenuAuthDTO.getTenantId();
        SysTenant sysTenant = sysTenantDao.selectById(tenantId);
        Assert.notNull(sysTenant,"租户记录不存在");
        Assert.isFalse(sysTenant.getStatus().equals(GlobalConstants.STATUS_99) , "操作异常,租户已销毁");
        List<SysTenantMenu> list = sysTenantMenuDao.selectListByTenantId(tenantId);
        if(CollUtil.isNotEmpty(list)){
            //删除所有租户数据，再重新建立新的关系数据
            List<Long> ids = list.stream().map(SysTenantMenu::getId).collect(Collectors.toList());
            sysTenantMenuDao.deleteBatchIds(ids);
        }
        List<Long> menuList = sysTenantMenuAuthDTO.getSelectList();
        List<SysTenantMenu> sysTenantMenus = Lists.newArrayList();
        for (int i = 0; i < menuList.size(); i++) {
            Long menuId = menuList.get(i);
            SysTenantMenu sysTenantMenu = SysTenantMenu.builder().tenantId(tenantId).menuId(menuId).build();
            sysTenantMenus.add(sysTenantMenu);
            //查询菜单下按钮集合
            List<SysPermission> menus = sysTenantMenuDao.selectButtonList(menuId);
            List<SysTenantMenu> idList = menus.stream().map(item -> SysTenantMenu.builder().tenantId(tenantId).menuId(item.getId()).build()).collect(Collectors.toList());
            sysTenantMenus.addAll(idList);
        }
        saveBatch(sysTenantMenus);
        //获取全部菜单id，包括目录，菜单，按钮
        Set<Long> idSet = sysTenantMenus.stream().map(SysTenantMenu::getMenuId).collect(Collectors.toSet());
        Long roleId = initSystemRole(tenantId);
        initRoleMenu(roleId,idSet,tenantId);
        initUserRole(roleId,tenantId);
    }

    /**
     * 初始化内置角色
     */
    private Long initSystemRole(Long tenantId){
        LambdaQueryWrapper<SysRole> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRole::getTenantId, tenantId);
        queryWrapper.eq(SysRole::getType, SystemType.SYSTEM.value());
        queryWrapper.eq(SysRole::getPermission, UserConstants.SYS_TENANT_ROLE_KEY);
        SysRole selectOne = sysRoleDao.selectOne(queryWrapper);
        if(selectOne == null){
            SysRole sysRole = SysRole.builder()
                    .type(SystemType.SYSTEM.value())
                    .name("租户管理员")
                    .permission(UserConstants.SYS_TENANT_ROLE_KEY)
                    .tenantId(tenantId)
                    .remark("系统内置租户角色")
                    .build();
            sysRoleDao.insert(sysRole);
            return sysRole.getId();
        }
        return selectOne.getId();
    }

    /**
     * 初始化角色与菜单关系
     * @param roleId
     * @return
     */
    private void initRoleMenu(Long roleId, Set<Long> menuList, Long tenantId){
        //先删除 再创建
        LambdaQueryWrapper<SysRoleMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleMenu::getRoleId, roleId);
        queryWrapper.eq(SysRoleMenu::getTenantId, tenantId);
        sysRoleMenuDao.delete(queryWrapper);

        List<SysRoleMenu> list = menuList.stream().map(menuId -> SysRoleMenu.builder().roleId(roleId).menuId(menuId).tenantId(tenantId).build()).collect(Collectors.toList());
        sysRoleMenuDao.insertBatch(list);
    }

    /**
     * 初始化用户与角色之间的关系
     * @param tenantId
     * @param roleId
     */
    private void initUserRole(Long roleId,Long tenantId){
        //根据租户id获取租户管理员账号
        List<SysUser> list = sysUserDao.selectUserListByTenantId(null, tenantId);
        if(!CollectionUtil.isEmpty(list)){
            list.forEach(sysUser -> {
                long count = sysUserRoleDao.selectUserRoleCount(sysUser.getId(), roleId, tenantId);
                if(count == 0){
                    SysUserRole tenantRole = SysUserRole.builder().id(IdUtil.getSnowflakeNextId()).userId(sysUser.getId()).roleId(roleId).tenantId(tenantId).build();
                    sysUserRoleDao.insert(tenantRole);
                }
                StpUtil.kickout(sysUser.getId());
            });
        }
    }

}

