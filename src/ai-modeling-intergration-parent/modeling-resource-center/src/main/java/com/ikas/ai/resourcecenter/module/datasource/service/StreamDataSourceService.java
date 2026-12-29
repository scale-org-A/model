package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.StreamDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.StreamDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;

/**
 * @desc: 数据流数据源 service
 * @author: wx
 * @date: 2023/7/5 15:23
 * @version: V1.0
 */
public interface StreamDataSourceService extends IService<DataSource> {

    DataSourceVO<StreamDataSource> addStreamDataSource(StreamDataSourceDTO dto);

    DataSourceVO<StreamDataSource> deleteStreamDataSource(Long id);

    DataSourceVO<StreamDataSource> updateStreamDataSource(StreamDataSourceDTO dto);

    DataSourceVO<StreamDataSource> getStreamDataSource(Long id);

    void checkStreamDataSource(int shardIndex, int shardTotal);

    boolean checkStreamDataSource(Long id);

}
