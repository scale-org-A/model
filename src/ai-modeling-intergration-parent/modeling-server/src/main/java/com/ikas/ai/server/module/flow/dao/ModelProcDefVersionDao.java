package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcDefVersion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @ClassName: ModelProcDefVersionDao
 * @description: 操作流程版本DAO
 * @author: qi.yilai
 * @create: 2024-12-09 17:32
 */
@Mapper
public interface ModelProcDefVersionDao extends BaseMapper<ModelProcDefVersion> {

    /**
     * 获取某个流程最大的版本
     *
     * @param modelProcDefId
     * @return
     */
    @Select("select max(version) from t_model_proc_def_version where model_proc_def_id=#{modelProcDefId}")
    Integer maxVersion(@Param("modelProcDefId") Long modelProcDefId);
}