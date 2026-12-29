package com.ikas.ai.resourcecenter.module.modelmarket.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.resourcecenter.module.modelmarket.model.ModelType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Classname ModelTypeDao
 * @Description TODO
 * @Version 1.0.0
 * @Date 2023/7/5 10:25
 * @Created by chen.junhong
 */
@Mapper
public interface ModelTypeDao extends BaseMapper<ModelType> {


    List<ModelType> getModelTypeList(@Param("parentId") Integer parentId,
                                     @Param("tenantId") Long tenantId,
                                     @Param("name") String name);

    void insertOrUpdate(List<ModelType> modelType);

}