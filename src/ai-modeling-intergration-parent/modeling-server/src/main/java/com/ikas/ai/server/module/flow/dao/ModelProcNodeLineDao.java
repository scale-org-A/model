package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcNodeLine;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 算法连线node
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:06
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcNodeLineDao extends BaseMapper<ModelProcNodeLine> {

    /**
     * 根据model_proc_def_id删除
     * @param id
     */
    @Delete("delete from t_model_proc_node_line where model_proc_def_id = #{id}")
    void deleteByDefId(@Param("id") Long id);
}
