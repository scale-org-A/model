package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysPermission;
import com.ikas.ai.auth.model.vo.RoleAuthVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysPermissionDao extends BaseMapper<SysPermission> {

    List<SysPermission> findPermissionByRole(@Param("roleIds") List<Long> roleIds,@Param("tenantId") Long tenantId);

    void setAuth(RoleAuthVO roleAuthVo);

    void deletePermissionByRoleId(@Param("roleId") Long roleId, @Param("tenantId") Long tenantId);

    List<SysPermission> getAllResource(Long tenantId);

    List<SysPermission> getResourceByUserName(@Param("tenantId")Long tenantId, @Param("userId") Long userId);

    List<Long> selectRoleIdsByPermId(@Param("menuId") Long menuId,@Param("tenantId") Long tenantId);

    void deleteRolePermByIds(@Param("list") List<Long> list);

    List<Long> recursionDeleteIds(Long id);

    List<SysPermission> selectMenuAllByTenant(@Param("tenantId") Long tenantId);

    List<SysPermission> selectMenuListByTenant(@Param("roleId") Long roleId, @Param("tenantId") Long tenantId);

}