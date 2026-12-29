package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.common.model.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    /**
     * 获取角色列表
     * @param name
     * @return
     */
    List<SysRole> pageQuery(String name);

    public List<SysRole> getRoles(Long tenantId, String name, String remark);

    List<SysRole> selectRoleList(Long tenantId);

    /**
     * 根据角色ID获取角色
     *
     * @param id
     * @return
     */
    public SysRole getRoleById(Long tenantId, Long id);

    /**
     * 增加角色
     *
     * @param sysRole
     * @return
     */
    public int addRole(SysRole sysRole);

    /**
     * 修改角色
     *
     * @param sysRole
     * @return
     */
    public int updateRole(SysRole sysRole);

    /**
     * 删除角色
     *
     * @param id
     * @return
     */
    public int deleteRole(Long id , Long tenantId);

    /**
     * 批量删除角色
     *
     * @param ids
     */
    public void deleteRoles(List<Long> ids, Long tenantId);

    void unAuth(Long roleId, List<Long> userIds, Long tenantId);

    void setUserRole(Long roleId, List<Long> userIds, Long tenantId);

    public List<SysRole> getRoleListByUserId(Long tenantId, Long userId);

}
