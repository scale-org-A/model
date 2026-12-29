package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.datasource.model.po.SourceSchemas;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * (SourceSchemas)表数据库访问层
 *
 * @author makejava
 * @since 2022-10-27 10:01:20
 */
@Mapper
public interface SourceSchemasDAO extends BaseMapper<SourceSchemas> {

    @Select("SELECT * FROM t_data_source_schemas where source_id = #{sourceId}")
    SourceSchemas selectBySource(@Param("sourceId") String sourceId);

}

