package com.ikas.ai.resourcecenter.module.authorization.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDB;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * (AuthorizationTables)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-07 15:43:52
 */
@Mapper
public interface AuthorizationDBDao extends BaseMapper<AuthorizationDB> {

    /**
     * 批量新增数据（MyBatis原生foreach方法）
     *
     * @param entities List<AuthorizationTables> 实例对象列表
     * @return 影响行数
     */
    int insertBatch(@Param("entities") List<AuthorizationDB> entities);

    /**
     * 批量新增或按主键更新数据（MyBatis原生foreach方法）
     *
     * @param entities List<AuthorizationTables> 实例对象列表
     * @return 影响行数
     * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
     */
    int insertOrUpdateBatch(@Param("entities") List<AuthorizationDB> entities);

    @Delete("delete from t_object_authorization_db where authorization_id = #{authId} and tenant_id = #{tenantId}")
    void removeById(@Param("authId") Long authId, @Param("tenantId") Long tenantId);


    /**
     * 根据authId查询记录
     * @param authId auth of id
     * @return list of AuthorizationDetailVO
     */
    @Select("SELECT * FROM t_object_authorization_db t WHERE t.authorization_id = #{authId}")
    List<AuthorizationDetailVO> getAuthApiListByAuthId(@Param("authId") Long authId);

    @Select(" select t1.*, " +
            "       t4.depart_name as orgName," +
            "       t3.name as roleName," +
            "       t5.name as groupName," +
            "       t2.real_name as realName" +
            "        from t_object_authorization_db t1" +
            "        left join  t_object_authorization t on t1.authorization_id = t.id " +
            "        left join t_sys_user t2 on t1.user_id = t2.id" +
            "        left join t_sys_role t3 on t1.role_id = t3.id" +
            "        left join t_sys_depart t4 on t1.org_id = t4.id" +
            "        left join t_sys_work_group t5 on t1.group_id = t5.id" +
            "        where t.id = #{authId} and t.tenant_id = #{tenantId}")
    List<AuthorizationDetailVO> selectAuthorizationDBList(@Param("authId") Long authId, @Param("tenantId") Long tenantId);

}

