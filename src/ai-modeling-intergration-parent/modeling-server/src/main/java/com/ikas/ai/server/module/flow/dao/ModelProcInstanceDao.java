package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.ModelProcInstance;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Description: 流程实例
 * @Author: qi.yilai
 * @Date: 2022/8/17 14:52
 * @Version: 1.0.0
 **/
@Mapper
public interface ModelProcInstanceDao extends BaseMapper<ModelProcInstance> {
    /**
     * 根据model_proc_def_id删除
     *
     * @param id
     */
    @Delete("delete from t_model_proc_instance where model_proc_def_id = #{id}")
    void deleteByDefId(@Param("id") Long id);

    /**
     * 根据modelDefId分组，取每组最新1条数据以外的数据
     *
     * @return
     */
    @Select("select id from t_model_proc_instance tmpi where tmpi.id not in (SELECT i.id from t_model_proc_instance i inner join t_model_proc_def d on i.id = d.current_proc_instance_id where `type` =1) and `type` =1 limit 10")
    List<ModelProcInstance> selectHistory();

    /**
     * 获取过期最大的实例id
     *
     * @return
     */
    @Select("SELECT max(id) FROM t_model_proc_instance t where t.create_time  < date_sub(now(), INTERVAL 3 day) and type =2")
    Long getAppMaxModelProcInstanceId();

    /**
     * 删除应用批处理和流处理产生的t_model_proc_instance记录
     *
     * @return
     */
    @Delete("DELETE FROM t_model_proc_instance where id < #{flowInstanceId} and type =2 and app_type != 2 limit 1000")
    Integer removeAppModelProcInstance(@Param("flowInstanceId")Long flowInstanceId);
}
