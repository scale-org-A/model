package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcNodeHistory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 算法节点dao
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:05
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcNodeHistoryDao extends BaseMapper<ModelProcNodeHistory> {
    /**
     * 根据model_proc_def_id删除
     *
     * @param id
     */
    @Delete("delete from t_model_proc_node_history where model_proc_def_id = #{id}")
    void deleteByDefId(@Param("id") Long id);
}
