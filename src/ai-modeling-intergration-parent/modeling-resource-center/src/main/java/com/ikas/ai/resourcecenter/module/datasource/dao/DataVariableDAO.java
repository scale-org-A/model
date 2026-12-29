package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataVariable;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DataVariableDAO extends BaseMapper<DataVariable> {

    @Delete("delete from t_data_variable where data_view_id = #{viewId}")
    boolean deleteByView(@Param("viewId") String viewId);

    @Select("select * from t_data_variable where create_by = #{username} and data_view_id=#{viewId}")
    List<DataVariable> listViewVarValuesByUser(String username, Long viewId);
}