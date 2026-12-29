package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.auth.model.vo.PermissionVO;
import com.ikas.ai.auth.model.vo.RoleAuthVO;
import com.ikas.ai.common.model.SysUser;

import java.util.List;

public interface SysPermissionService extends IService<SysPermission> {

    List<SysPermission> pageQuery(Long tenantId, String name, Integer type, Integer level);
    public List<SysPermission> queryNotButtonList(Long tenantId) ;
    List<String> selectAll();
    public List<SysPermission> selectList(Long tenantId, String name, Integer type, Integer level);
    List<SysPermission> selectMenuListByTenant(Long roleId, Long tenantId);
    public void deleteById(Long tenantId, Long id);
    public List<SysPermission> getPermissionListByRoleId(Long roleId, Long tenantId) ;
    public void setAuth(RoleAuthVO roleAuthVo);
    public void saveOrUpdatePermission(SysPermission sysPermission);
    public void generateButton(PermissionVO permissionVo);
    List<SysPermission> getUserResources(Long tenantId, Long userId);
    List<String> getUserPermissions(SysUser sysUser);
}
