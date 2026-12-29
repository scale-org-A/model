package com.ikas.ai.resourcecenter.module.datasource.handler;

import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.TableTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.STableTagQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;

import java.io.InputStream;
import java.util.List;

/**
 * @desc: 数据源 eHandler
 * @author: wx
 * @date: 2023/9/11 15:48
 * @version: V1.0
 */
public interface IDataSourceHandler {

    /**
     * 查询数据源数据
     * @param dataSource
     * @param dto
     * @return
     */
    List<List<Object>> list(DataSource dataSource, DataSourceDataQueryDTO dto);

    /**
     * 统计数据源大小
     * @param dataSource
     * @param dto
     * @return
     */
    long count(DataSource dataSource, DataSourceDataQueryDTO dto);

    /**
     * 获取数据源字段（列名）
     * @param dataSource
     * @param tableName
     * @return
     */
    List<ColumnVO> title(DataSource dataSource, String tableName);

    /**
     * 获取表信息
     *
     * @param dataSource
     * @param dto
     * @return
     */
    List<TableInfoVO> tables(DataSource dataSource, TableQueryDTO dto);

    /**
     * 获取表标签信息
     * @param dataSource
     * @param dto
     * @return
     */
    List<STableTagInfoVO> tableTags(DataSource dataSource, STableTagQueryDTO dto);

    /**
     * 支持数据源类型
     * @return
     */
    DataSourceTypeEnum support();

}
