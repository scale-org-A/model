package com.ikas.ai.server.module.flow.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.flow.model.PublishModelProc;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Description: 流程发布dao
 * @Author: qi.yilai
 * @Date: 2022/11/1 15:10
 * @Version: 1.0.0
 **/
@Mapper
public interface PublishModeProcDao extends BaseMapper<PublishModelProc> {
    @Select("SELECT * FROM t_publish_model_proc where JSON_SEARCH(data_source_ids, 'one', #{dataSourceId}) is not null")
    List<PublishModelProc> queryPublishModelProcByDataSourceId(@Param("dataSourceId") String dataSourceId);

    @Select("SELECT * FROM t_publish_model_proc where JSON_SEARCH(data_view_ids, 'one', #{dataViewId}) is not null")
    List<PublishModelProc> queryPublishModelProcByDataViewId(@Param("dataViewId") String dataViewId);
}
