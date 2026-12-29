package com.ikas.ai.server.module.data.dao;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.data.entity.DataSet;
import com.ikas.ai.server.module.data.entity.DataSetJoinStore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * 数据集表
 */
@Mapper
public interface DataSetDAO extends BaseMapper<DataSet> {

    List<DataSetJoinStore> listByProjectId(@Param("projectId") Long projectId);

    @Select("SELECT * FROM t_data_set where model_project_id=#{projectId} and md5= #{md5}")
    DataSet queryByMd5(@Param("projectId") Long projectId, @Param("md5") String md5);


    JSONObject selectDataSource(@Param("dataSetId") Long dataSetId);

    DataSetJoinStore getByDataSetId(@Param("id") Long id);
}
