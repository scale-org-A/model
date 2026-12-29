package com.ikas.ai.server.module.data.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.data.entity.DataSetFile;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 数据集分片存储上传详情
 *
 * @author hu.bowei
 * @date 2022-09-01 16:39:18
 */
@Mapper
public interface DataSetFileDAO extends BaseMapper<DataSetFile> {

    @Select("SELECT * FROM t_data_set_file where data_set_id= #{dataSetId}")
    List<DataSetFile> listByDataSetId(@Param("dataSetId") Long dataSetId);

    @Delete("DELETE FROM t_data_set_file where data_set_id = #{dataSetId}")
    Integer deleteByDataSetId(@Param("dataSetId") Long dataSetId);

    @Select("SELECT * FROM t_data_set_file where slice_md5= #{sliceMd5} and file_index= #{fileIndex} and data_set_id= #{dataSetId}")
    DataSetFile queryBySliceMd5(@Param("sliceMd5") String sliceMd5, @Param("fileIndex") Integer fileIndex, @Param("dataSetId") Long dataSetId);

}
