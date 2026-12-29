package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.FileDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.FileDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;

import java.util.List;
import java.util.Set;

/**
 * @desc: 文件类型数据源
 * @author: wx
 * @date: 2023/7/7 17:25
 * @version: V1.0
 */
public interface FileDataSourceService extends IService<DataSource> {

    DataSourceVO<FileDataSource> insertOrUpdate(FileDataSourceAddOrUpdateDTO fileDataSourceAddOrUpdateDTO);

    DataSourceVO<FileDataSource> addFileDataSource(FileDataSourceDTO dto);

    DataSourceVO<FileDataSource> addFileDataSource2(FileDataSourceDTO dto);

    DataSourceVO<FileDataSource> deleteFileDataSource(Long id);

    DataSourceVO<FileDataSource> updateFileDataSource(DataSourceDTO<?> dto);

    DataSourceVO<FileDataSource> getFileDataSource(Long id);

    List<DataSource> listFileDataSource(DataSourceQueryDTO dto);

    Set<String> listFileType();

}
