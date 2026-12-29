package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.datasource.model.DataSourceCountTables;
import org.apache.ibatis.annotations.Mapper;

/**
 * (DataSourceCountTables)表数据库访问层
 * @author makejava
 * @since 2023-09-23 17:10:22
 */
@Mapper
public interface DataSourceCountTablesDao extends BaseMapper<DataSourceCountTables> {

}

