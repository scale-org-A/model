package com.ikas.ai.resourcecenter.module.datasource.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Driver;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author deng.baohui
 * @description 针对表【t_data_driver(驱动管理类)】的数据库操作Mapper
 * @createDate 2022-10-18 14:55:42
 * @Entity com.ikas.udc.biz.model.Driver
 */
@Mapper
public interface DriverDAO extends BaseMapper<Driver> {
}




