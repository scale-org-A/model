package com.ikas.ai.resourcecenter.module.authorization.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.authorization.model.Authorization;
import com.ikas.ai.resourcecenter.module.authorization.model.AuthorizationDB;
import com.ikas.ai.resourcecenter.module.authorization.model.vo.*;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 对象授权表，包含数据源，模型，组件等(Authorization)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-07 15:43:51
 */
public interface AuthorizationDao extends BaseMapper<Authorization> {

    /**
    * 批量新增数据（MyBatis原生foreach方法）
    *
    * @param entities List<Authorization> 实例对象列表
    * @return 影响行数
    */
    int insertBatch(@Param("entities") List<Authorization> entities);

    /**
    * 批量新增或按主键更新数据（MyBatis原生foreach方法）
    *
    * @param entities List<Authorization> 实例对象列表
    * @return 影响行数
    * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
    */
    int insertOrUpdateBatch(@Param("entities") List<Authorization> entities);

//    List<Authorization> selectByIds(@Param("idList") List<Long> idList, @Param("userId") Long userId, @Param("tenantId") Long tenantId);

    void remove(@Param("authId") Long authId);

    void removeDetail(@Param("authId") Long authId);
    void removeDB(@Param("authId") Long authId);
    void removeAuthorization(@Param("authId") Long authId);

    List<AuthorizationDB> selectDataBaseByUser(SysUser sysUser);

    List<ModelAuthorizationVO> selectModelByUser(SysUser sysUser);

    List<ComponentAuthorizationVO> selectComponentByUser(SysUser sysUser);

    List<TemplateAuthorizationVO> selectTemplateByUser(SysUser sysUser);

    List<DataSetAuthorizationVO> selectDataSetByUser(SysUser sysUser);

    List<Long> getUserListByType(@Param("name") String name, @Param("objectId") Long objectId,@Param("tenantId") Long tenantId);

    void removeByTenantObj(@Param("objectId") Long objectId, @Param("tenantId") Long tenantId);

    List<AuthorizationVO> selectAuthorizations(@Param("type") String type,@Param("objectId") Long objectId,@Param("tenantId") Long tenantId);

    @Select("select * from t_object_authorization where object_id = #{objectId}")
    Authorization selectDataAuthByObjectId(Long objectId);

    void deleteExist(@Param("authId") Long authId, @Param("tenantId") Long tenantId,@Param("type") String type);

    List<Authorization> selectMyAuthorizationList(@Param("type") String type,@Param("objectId") Long objectId,@Param("sysUser") SysUser sysUser,
                                                  @Param("groupIdList") List<Long> groupIdList, @Param("roleIdList") List<Long> roleIdList);
}

