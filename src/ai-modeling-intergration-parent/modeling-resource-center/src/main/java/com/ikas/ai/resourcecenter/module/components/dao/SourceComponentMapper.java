package com.ikas.ai.resourcecenter.module.components.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.components.model.dto.CompsUnionDto;
import com.ikas.ai.resourcecenter.module.components.model.po.SourceComponent;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionTreeVo;
import com.ikas.ai.resourcecenter.module.components.model.vo.CompsUnionVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 算法节点类型 Mapper 接口
 * </p>
 *
 * @author wuyf
 * @since 2023-07-07
 */
public interface SourceComponentMapper extends BaseMapper<SourceComponent> {
    /**
     * 根据用户信息查询组件
     * @param user 登录的用户信息
     * @param compsDto 查询条件dto
     * @param userWorkGroupIds 用户工作组Ids
     * @return List
     */
    List<CompsUnionVo> listByUser(@Param("user") SysUser user,
                                  @Param("compsDto") CompsUnionDto compsDto,
                                  @Param("userWorkGroupIds") List<Long> userWorkGroupIds);

    List<CompsUnionVo> listQuery(@Param("user") SysUser user,
                                  @Param("compsDto") CompsUnionDto compsDto);

    /**
     * 根据角色id及组件名查询内置组件
     * @param roleList
     * @param name
     * @return
     */
    List<CompsUnionTreeVo> selectBuildInComponent(@Param("roleList") List<String> roleList, @Param("name") String name, @Param("classifyId") Long classifyId);
}
