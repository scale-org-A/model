package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.common.model.NodeConfig;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 算法节点配置
 * @Author: qi.yilai
 * @Date: 2022/8/19 18:08
 * @Version: 1.0.0
 **/
@Mapper
public interface NodeConfigDao extends BaseMapper<NodeConfig> {
    /**
     * 根据model_proc_def_id删除
     * @param id
     */
    @Delete("delete from t_node_config where model_proc_def_id = #{id}")
    void deleteByDefId(@Param("id") Long id);



}
