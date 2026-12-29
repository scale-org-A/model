package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.WorkGroup;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WorkGroupDao extends BaseMapper<WorkGroup> {

    void deleteAuth(@Param("groupId") Long groupId,@Param("tenantId") Long tenantId);

    void delUserGroup(Long groupId);

    @Delete("delete from t_sys_work_group where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);}
