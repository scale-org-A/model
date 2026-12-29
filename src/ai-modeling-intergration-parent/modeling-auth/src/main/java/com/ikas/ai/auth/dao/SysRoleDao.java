package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysRole;
import com.ikas.ai.common.model.SysUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 获取用户角色相关信息
 */
@Mapper
public interface SysRoleDao extends BaseMapper<SysRole> {

    /**
     * 获取角色信息
     *
     * @param name
     * @param remark
     * @return
     */
    List<SysRole> getRoles(@Param("tenantId")Long tenantId, @Param("name") String name, @Param("remark") String remark);

    /**
     * 根据角色ID获取角色
     * @param id
     * @return
     */
    SysRole getRole(@Param("tenantId") Long tenantId,@Param("id") Long id);

    /**
     * 根据角色名称获取角色
     * @param name
     * @return
     */
    SysRole getRoleByName(@Param("tenantId") Long tenantId ,@Param("name") String name);


    /**
     * 删除角色
     * @param id
     * @return
     */
    int deleteRole( @Param("tenantId") Long tenantId, @Param("id") Long id);

    /**
     * 批量删除角色
     * @param ids
     * @return
     */
    int deleteRoles( @Param("tenantId") Long tenantId, @Param("ids") List<Long> ids);

    /**
     * 获取用户角色列表
     * @param tenantId
     * @param userId
     * @return
     */
    List<SysRole> getRoleListById(@Param("tenantId") Long tenantId, @Param("userId") Long userId);

    /**
     * 插入用户和角色之间的关系
     * @param userId
     * @param roleIds
     */
    void insertUserRole(@Param("tenantId") Long tenantId, @Param("userId") Long userId, @Param("roleIds") List<Long> roleIds);

    /**
     * 删除用户和角色之间的关系
     * @param userId
     */
    void deleteRoleByUserId(@Param("tenantId") Long tenantId, @Param("userId") Long userId);

    /**
     * 查询角色id下所有用户信息
     * @param roleId
     * @return
     */
    List<SysUser> getUsersByRoleId(@Param("tenantId") Long tenantId, @Param("roleId") Long roleId);

    /**
     * 通过用户id查询角色列表
     * @param name
     * @param userName
     * @param userId
     * @return
     */
    List<SysRole> getRolesByUserId(@Param("name") String name,  @Param("userId") Long userId, @Param("userName") String userName, @Param("tenantId") Long tenantId,@Param("isAdmin") Boolean isAdmin);

    /**
     * 解除用户和角色之间的关系
     * @param roleId
     * @param userIds
     */
    void unAuth(@Param("roleId") Long roleId, @Param("userIds") List<Long> userIds, @Param("tenantId") Long tenantId);

    /**
     * 角色批量关联用户
     * @param roleId
     * @param userIds
     */
    void setUserRole(@Param("roleId") Long roleId, @Param("userIds") List<Long> userIds, @Param("tenantId") Long tenantId);

    /**
     * 删除资源中心 授权关系
     * @param roleId
     * @param tenantId
     */
    void deleteAuth(@Param("roleId") Long roleId,@Param("tenantId") Long tenantId);

    @Delete("delete from t_sys_role where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}
