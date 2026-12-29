package com.ikas.ai.resourcecenter.module.mete.service;

import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.model.dto.BindDatasourceDTO;

/**
 * @desc: 数据源关联服务
 * @author: wx
 * @date: 2024/4/15 11:26
 * @version: V1.0
 */
public interface BindDatasourceService {

    void bindDatasource(DataSource ds, BindDatasourceDTO dto);

    void checkParams(BindDatasourceDTO dto);

    SourceStrategyEnum support();

}
