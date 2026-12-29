package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.dto.UserDepartDTO;
import com.ikas.ai.auth.model.vo.SysUserVO;
import com.ikas.ai.common.model.SysUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 获取用户相关信息
 */
@Mapper
public interface SysUserDao extends BaseMapper<SysUser> {

    /**
     * 获取用户信息
     * @param userName
     * @return
     */
    public SysUserVO getUser(@Param("userName") String userName, @Param("tenantId") Long tenantId);

    /**
     * 更新最后登录时间
     * @param id
     */
    @Update("update t_sys_user set last_login_time = current_time where id = #{id}")
    void updateLastLoginTime(Long id);

    /**
     * 修改用户头像
     *
     * @param sysUser
     */
    void updateUserAvatar(SysUser sysUser);

    /**
     * 通过用户名称查找用户信息
     * @param userName
     * @return
     */
    SysUser getUserByName(@Param("userName") String userName , @Param("tenantId") Long tenantId);

    /**
     * 用户分页查询
     *
     * @param sysUser
     * @return
     */
    List<SysUserVO> listPage(SysUser sysUser);


    List<String> selectByIds(@Param("ids") List<String> ids);

    /**
     * 根据角色id查询 关联的所有用户信息
     * @param roleIds
     * @return
     */
    List<SysUser> selectByRoleId(@Param("roleIds") List<Long> roleIds,@Param("tenantId") Long tenantId);

    /**
     * 根据部门id查询用户列表
     * @param departId 部门id
     * @param queryParam 查询条件
     * @return
     */
    List<SysUser> listByDepartId(@Param("departId") String departId, @Param("queryParam") String queryParam);

    /**
     * 查询与当前角色没有绑定的用户列表
     * @param roleId
     * @param queryParam
     * @param status
     * @return
     */
    List<SysUserVO> pageQueryByRoleId(@Param("roleId") String roleId, @Param("queryParam") String queryParam, @Param("status") Integer status,@Param("tenantId") Long tenantId);

    /**
     * 通过租户id获取所属管理员用户列表,
     * @param tenantId
     * @return
     */
    List<SysUser> selectUserListByTenantId(@Param("departId") Long departId,@Param("tenantId") Long tenantId);

    /**
     * 通过租户id获取所属用户列表,
     * @param tenantId
     * @return
     */
    List<SysUser> selectUsersByTenantId(@Param("departId") Long departId,@Param("tenantId") Long tenantId);

    void deleteBatchByIds(@Param("tenantId") Long tenantId, @Param("idList") List<Long> idList);

    @Delete("delete from t_sys_user where tenant_id = #{tenantId}")
    void deleteUserByTenantId(Long tenantId);


    void delUserDept(Long deptId);

    /**
     * 需改用户组织架构
     * @param userDepartDTO
     */
    void updateUserDept(UserDepartDTO userDepartDTO);

    void updateUser(@Param("ids") List<Long> ids);

    @Update("update t_sys_user set group_id = null where group_id = #{groupId}")
    void setUserGroupIdNULL(Long groupId);
}
