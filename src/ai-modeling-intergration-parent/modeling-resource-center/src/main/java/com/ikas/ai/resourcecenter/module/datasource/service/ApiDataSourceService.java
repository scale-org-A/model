package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceAccessDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.ApiDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.ApiDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import org.springframework.http.HttpMethod;

import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/5 15:23
 * @version: V1.0
 */
public interface ApiDataSourceService extends IService<DataSource> {

    DataSourceVO<ApiDataSource> addApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto);

    DataSourceVO<ApiDataSource> deleteApiDataSource(Long id);

    DataSourceVO<ApiDataSource> updateApiDataSource(DataSourceDTO<ApiDataSourceDTO> dto);

    DataSourceVO<ApiDataSource> getApiDataSource(Long id);

    List<DataSource> listApiDataSource(DataSourceQueryDTO dto);

    String accessApiDataSource(ApiDataSourceAccessDTO dto);

    void checkApiDataSource(int shardIndex, int shardTotal);

    boolean checkApiDataSource(Long id);

    boolean checkApiDataSource(String url, HttpMethod method);

}
