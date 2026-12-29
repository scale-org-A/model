package com.ikas.ai.auth.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.WorkGroupUser;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 工作组成员表(WorkGroupUser)表数据库访问层
 *
 * @author makejava
 * @since 2023-07-04 17:09:52
 */
@Mapper
public interface WorkGroupUserDao extends BaseMapper<WorkGroupUser> {

    /**
    * 批量新增数据（MyBatis原生foreach方法）
    *
    * @param entities List<WorkGroupUser> 实例对象列表
    * @return 影响行数
    */
    int insertBatch(@Param("entities") List<WorkGroupUser> entities);

    void updateBatch(@Param("list") List<WorkGroupUser> list);

    /**
    * 批量新增或按主键更新数据（MyBatis原生foreach方法）
    *
    * @param entities List<WorkGroupUser> 实例对象列表
    * @return 影响行数
    * @throws org.springframework.jdbc.BadSqlGrammarException 入参是空List的时候会抛SQL语句错误的异常，请自行校验入参
    */
    int insertOrUpdateBatch(@Param("entities") List<WorkGroupUser> entities);

    /**
     * 根据组id查询所有用户数据
     * @param workGroupId
     * @return
     */
    List<WorkGroupUser> selectByWorkGroupId(Long workGroupId);

    /**
     * 根据组id删除用户数据
     * @param id
     */
    @Delete("delete from t_sys_work_group_user where work_group_id = #{workGroupId}")
    void deleteUsersByGroupId(Long id);

    @Delete("delete from t_sys_work_group_user where tenant_id = #{tenantId}")
    void deleteByTenantId(Long tenantId);
}

