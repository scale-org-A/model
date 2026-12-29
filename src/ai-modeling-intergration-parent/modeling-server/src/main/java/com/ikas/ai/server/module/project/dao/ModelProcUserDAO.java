package com.ikas.ai.server.module.project.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.project.model.entity.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户管理、参与的工程
 *
 * @author hubowei
 * @email hu.bowei@ikasinfo.com
 * @date 2022-11-04 09:35:30
 */
@Mapper
public interface ModelProcUserDAO extends BaseMapper<ModelProcUser> {

    List<ModelProjectJoinProcDef> listPage(@Param("name") String name,@Param("userId") Long userId,@Param("type") Integer type);

    List<ModelProjectUserJoinUser> userPageList(@Param("modelProjectId") Long modelProjectId);

    List<ModelProjectJoinModelProUser> modelProjectList(@Param("userId") Long userId);

    ModelProjectJoinModelProUser modelProject(@Param("userId") Long userId, @Param("projectId")Long projectId);

    Integer deleteByModelProjectId(@Param("modelProjectId") Long modelProjectId);


    List<String> selectAdminList(@Param("modelProjectId") Long modelProjectId);
}