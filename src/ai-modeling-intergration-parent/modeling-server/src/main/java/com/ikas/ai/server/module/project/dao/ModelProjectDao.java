package com.ikas.ai.server.module.project.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.project.model.entity.ModelProject;
import com.ikas.ai.server.module.project.model.entity.ModelProjectJoinProcDef;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ModelProjectDao extends BaseMapper<ModelProject> {

    List<ModelProjectJoinProcDef> listPage(@Param("name") String name, @Param("tenantId")Long tenantId);
}
