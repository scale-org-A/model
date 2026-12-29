package com.ikas.ai.resourcecenter.module.workgroup.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.WorkGroup;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 工作组表 Mapper 接口
 * </p>
 *
 * @author wuyf
 * @since 2023-07-11
 */
public interface SysWorkGroupDao extends BaseMapper<WorkGroup> {

    List<WorkGroup> getUserGroupList(@Param("userId") Long userId);
}
