package com.ikas.ai.resourcecenter.module.authorization.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDetail;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.AuthorizationDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 授权明细表(AuthorizationDetail)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
@Mapper
public interface AuthorizationDetailDao extends BaseMapper<AuthorizationDetail> {

    /**
    * 批量新增数据（MyBatis原生foreach方法）
    *
    * @param entities List<AuthorizationDetail> 实例对象列表
    * @return 影响行数
    */
    int insertBatch(@Param("entities") List<AuthorizationDetail> entities);

    /**
    * 批量新增或按主键更新数据（MyBatis原生foreach方法）
    *
    * @param entities List<AuthorizationDetail> 实例对象列表
    * @return 影响行数
    * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
    */
    int insertOrUpdateBatch(@Param("entities") List<AuthorizationDetail> entities);

    List<AuthorizationDetailVO> selectAuthorizationDetailList(@Param("id") Long id, @Param("tenantId") Long tenantId);


    List<AuthorizationDetailVO> selectListByObjectTenantId(@Param("objectId") Long objectId, @Param("tenantId") Long tenantId);

    void removeByTenantObj(@Param("objectId") Long objectId, @Param("tenantId") Long tenantId);

    /**
     * 根据authId查询记录
     * @param authId auth of id
     * @return list of AuthorizationDetailVO
     */
    @Select("SELECT * FROM t_object_authorization_detail t " +
            "WHERE t.authorization_id = #{authId}")
    List<AuthorizationDetailVO> getAuthApiListByAuthId(@Param("authId") Long authId);
}

