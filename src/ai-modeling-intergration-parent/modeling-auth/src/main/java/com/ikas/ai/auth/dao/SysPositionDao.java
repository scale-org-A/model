package com.ikas.ai.auth.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysPosition;
import com.ikas.ai.common.model.SysPositionLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 职务表
 * @Author: dbh
 * @Date: 2019-09-19
 * @Version: V1.0
 */
@Mapper
public interface SysPositionDao extends BaseMapper<SysPosition> {

    /**
     * 通过部门id查询职务列表
     * @param departId
     * @return
     */
    List<SysPosition> queryPostListByDeptId(@Param("departId") Long departId,@Param("tenantId") Long tenantId);

    List<SysPositionLevel> queryPostLevelList();
}
