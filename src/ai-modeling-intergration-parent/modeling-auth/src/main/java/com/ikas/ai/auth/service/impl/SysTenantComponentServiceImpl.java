package com.ikas.ai.auth.service.impl;

import cn.hutool.core.lang.Assert;
import com.alibaba.druid.sql.ast.TDDLHint;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ikas.ai.auth.dao.SysRoleComponentDao;
import com.ikas.ai.auth.dao.SysRoleDao;
import com.ikas.ai.auth.dao.SysTenantComponentDao;
import com.ikas.ai.auth.dao.SysTenantDao;
import com.ikas.ai.auth.model.SourceComponent;
import com.ikas.ai.auth.model.SysRoleComponent;
import com.ikas.ai.auth.model.SysTenant;
import com.ikas.ai.auth.model.SysTenantComponent;
import com.ikas.ai.auth.model.dto.SysTenantComponentDTO;
import com.ikas.ai.auth.service.SysTenantComponentService;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.common.constant.UserConstants;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.common.model.base.PageQuery;
import com.ikas.ai.common.model.dto.TemplateNodeDto;
import com.ikas.ai.common.satoken.utils.LoginHelper;
import com.ikas.ai.common.utils.CollectionUtil;
import com.ikas.ai.enums.SystemType;
import com.ikas.ai.exception.BusinessException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: wang.qining
 * @date: 2024/8/9 14:32
 */
@Service
public class SysTenantComponentServiceImpl extends ServiceImpl<SysTenantComponentDao, SysTenantComponent> implements SysTenantComponentService {

    @Resource
    private SysTenantDao sysTenantDao;
    @Resource
    private SysTenantComponentDao sysTenantComponentDao;
    @Resource
    private SysRoleDao sysRoleDao;
    @Resource
    private SysRoleComponentDao sysRoleComponentDao;

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void componentAuth(SysTenantComponentDTO sysTenantComponentDTO) {
        List<String> componentList = sysTenantComponentDTO.getSelectList();
        if (CollectionUtil.isEmpty(componentList)) {
            // 未授权组件
            return;
        }
        Long tenantId = sysTenantComponentDTO.getTenantId();
        SysTenant sysTenant = sysTenantDao.selectById(tenantId);
        Assert.notNull(sysTenant,"租户记录不存在");
        Assert.isFalse(sysTenant.getStatus().equals(GlobalConstants.STATUS_99) , "租户已销毁");
        List<SysTenantComponent> list = lambdaQuery().eq(SysTenantComponent::getTenantId, tenantId).list();
        if (!CollectionUtil.isEmpty(list)) {
            // 删除所有租户数据，再重新建立新的关系数据
            list.stream().map(SysTenantComponent::getId).collect(Collectors.toList()).forEach(id ->{
                sysTenantComponentDao.deleteById(id);
            });
        }
        List<SysTenantComponent> tenantComponentList = componentList.stream()
                .map(componentName -> SysTenantComponent.builder().tenantId(tenantId).componentName(componentName).build())
                .collect(Collectors.toList());
        saveBatch(tenantComponentList);
        // 初始化内置角色(租户管理员)
        Long roleId = initSystemRole(tenantId);
        // 初始化内置角色(租户管理员)与组件的关系数据
        initRoleComponent(roleId, componentList, tenantId);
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

    private void initRoleComponent(Long roleId, List<String> componentList, Long tenantId) {
        // 先删除再创建
        LambdaQueryWrapper<SysRoleComponent> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleComponent::getRoleId, roleId);
        queryWrapper.eq(SysRoleComponent::getTenantId, tenantId);
        sysRoleComponentDao.delete(queryWrapper);

        componentList.forEach(componentName -> {
            SysRoleComponent sysRoleComponent = SysRoleComponent.builder().roleId(roleId).componentName(componentName).tenantId(tenantId).build();
            sysRoleComponentDao.insert(sysRoleComponent);
        });
    }

    @Override
    public List<SourceComponent> componentList(PageQuery query) {
        List<SourceComponent> componentList = sysTenantComponentDao.componentList();
        if (query != null) {
            PageHelper.startPage(query.getPage(), query.getSize());
        }
        componentList.stream().map(component -> {
            //html格式转义修改
            if (StringUtils.isNotBlank(component.getCompFuncDesc())) {
                component.setCompFuncDesc(HtmlUtils.htmlUnescape(component.getCompFuncDesc()));
            }
            return component;
        }).collect(Collectors.toList());
        return componentList;
    }

    @Override
    public List<TemplateNodeDto> selectComponentByTenant(Long roleId, Long tenantId) {
        List<TemplateNodeDto> list;
        if (roleId == null) {
            list = sysTenantComponentDao.selectComponentListByTenant(tenantId);
        } else {
            list = sysTenantComponentDao.selectComponentListByRole(roleId);
        }
        list.stream().map(dto -> {
            //html格式转义修改
            if (StringUtils.isNotBlank(dto.getFunctionDesc())) {
                dto.setFunctionDesc(HtmlUtils.htmlUnescape(dto.getFunctionDesc()));
            }
            return dto;
        }).collect(Collectors.toList());
        return list;
    }

    @Override
    public void setComponent(Long tenantId, Long roleId, List<String> componentList) {
        // 先删除当前角色已授权组件数据
        sysRoleComponentDao.delete(new LambdaQueryWrapper<SysRoleComponent>().eq(SysRoleComponent::getRoleId, roleId));

        componentList.forEach(componentName -> {
            sysRoleComponentDao.insert(SysRoleComponent.builder().tenantId(tenantId)
                    .roleId(roleId).componentName(componentName).build());
        });
    }

    @Override
    public List<TemplateNodeDto> getUserComponents(SysUser sysUser) {
        List<TemplateNodeDto> result = new ArrayList<>();
        List<SysRole> roles = sysRoleDao.getRoleListById(sysUser.getTenantId(), sysUser.getId());
        if (!CollectionUtil.isEmpty(roles)) {
            List<Long> roleIds = roles.stream().filter(item -> item != null).map(role -> role.getId()).collect(Collectors.toList());
            List<TemplateNodeDto> components = sysRoleComponentDao.getComponentByRoleId(roleIds, sysUser.getTenantId() == null ? LoginHelper.getTenantId() : sysUser.getTenantId());
            result.addAll(components);
        }
        return result;
    }
}
