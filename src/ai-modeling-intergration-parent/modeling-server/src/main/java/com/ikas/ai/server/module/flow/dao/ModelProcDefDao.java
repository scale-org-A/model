package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcDef;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @Description: 流程Dao
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:29
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcDefDao extends BaseMapper<ModelProcDef> {

    @Select("SELECT * FROM t_model_proc_def where JSON_SEARCH(data_source_ids, 'one', #{dataSourceId}) is not null")
    List<ModelProcDef> queryProcDefForDataSource(@Param("dataSourceId") String dataSourceId);

    @Select("SELECT * FROM t_model_proc_def where JSON_SEARCH(data_view_ids, 'one', #{dataViewId}) is not null")
    List<ModelProcDef> queryProcDefForDataView(@Param("dataViewId") String dataViewId);

    @Select("SELECT id, name, create_time, update_time  FROM t_model_proc_def WHERE model_project_id=#{projectId}")
    List<ModelProcDef> listForSimplyInfo(@Param("projectId") Long projectId);

    @Update("update t_model_proc_def set current_proc_instance_id = 0 where id = #{modelProcDefId}")
    void resetModelProcDefCurrentInstanceId(@Param("modelProcDefId") Long modelProcDefId);
}
