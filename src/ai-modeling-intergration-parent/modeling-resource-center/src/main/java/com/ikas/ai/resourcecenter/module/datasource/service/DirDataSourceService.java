package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceAddOrUpdateDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DirDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DirDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;

/**
 * @desc: 文件类型数据源
 * @author: wx
 * @date: 2023/7/7 17:25
 * @version: V1.0
 */
public interface DirDataSourceService extends IService<DataSource> {

    DataSourceVO<DirDataSource> addDirAllFileInfo(DirDataSourceAddOrUpdateDTO dirDataSourceDTO);

    DataSourceVO<DirDataSource> addDirDataSource(DirDataSourceDTO dto);

    DataSourceVO<DirDataSource> addDirDataSource2(DirDataSourceDTO dto);

    DataSourceVO<DirDataSource> deleteDirDataSource(Long id);

    DataSourceVO<DirDataSource> updateDirDataSource(DataSourceDTO<?> dto);

    DataSourceVO<DirDataSource> getDirDataSource(Long id);

}
