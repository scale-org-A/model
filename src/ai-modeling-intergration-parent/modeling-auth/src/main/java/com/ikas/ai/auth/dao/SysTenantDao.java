package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.auth.model.SysTenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @Description: 租户mapper接口
 * @author: dbh
 */
@Mapper
public interface SysTenantDao extends BaseMapper<SysTenant> {

    @Select("select * from t_sys_tenant where tenant_no = #{tenantNo}")
    SysTenant getByNo(@Param("tenantNo") String tenantNo);

    @Update("update t_sys_tenant set status = #{status} where id = #{id}")
    void deleteTenant(@Param("id") Long id, @Param("status") Integer status);

}
