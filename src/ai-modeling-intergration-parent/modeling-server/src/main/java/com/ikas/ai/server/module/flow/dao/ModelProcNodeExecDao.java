package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcNodeExec;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 节点执行实例
 * @Author: qi.yilai
 * @Date: 2022/8/17 17:01
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcNodeExecDao extends BaseMapper<ModelProcNodeExec> {
    /**
     * 根据model_proc_def_id删除 1000条记录
     * @param id
     */
    @Delete("delete from t_model_proc_node_exec where model_proc_def_id = #{id} limit 1000")
    Integer deleteByDefIdLimit(@Param("id") Long id);

    List<ModelProcNodeExec> selectByModelProcDefId(@Param("modelProcDefId") Long modelProcDefId);

    List<ModelProcNodeExec> selectHistoryByModelProcInstanceIds(@Param("instanceIds") List<Long> instanceIds);

    @Delete("delete from t_model_proc_node_exec where model_proc_instance_id < #{flowInstanceId} and type = 2 and app_type != 2 limit 1000")
    Integer deleteProcNodeExecSmallerThanFlowInstanceId(@Param("flowInstanceId")Long flowInstanceId);
}
