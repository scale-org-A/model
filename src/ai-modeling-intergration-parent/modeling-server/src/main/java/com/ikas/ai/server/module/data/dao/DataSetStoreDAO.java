package com.ikas.ai.server.module.data.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ikas.ai.server.module.data.entity.DataSetStore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;


/**
 * 数据集表
 */
@Mapper
public interface DataSetStoreDAO extends BaseMapper<DataSetStore> {

    DataSetStore selectByDataSetId(@Param("dataSetId") Long dataSetId);

    /**
     * 根据配置id获取集合名称
     *
     * @param setIds 配置id集合
     * @return java.util.List<com.ikas.ai.server.module.data.entity.DataSetStore>
     * @author ly
     */
    List<DataSetStore> listCollectionNames(@Param("setIds") Collection<Long> setIds);

    /**
     * 根据分布式表名称查找 dataStore
     * @param distributeCollection
     * @return
     */
    DataSetStore getDataStoreByCollectionName(@Param("distributeCollection")String distributeCollection);
}
