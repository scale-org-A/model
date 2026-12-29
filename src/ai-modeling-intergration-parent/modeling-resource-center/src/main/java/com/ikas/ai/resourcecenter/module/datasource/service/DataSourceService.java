package com.ikas.ai.resourcecenter.module.datasource.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.SysUser;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceDataQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceDataVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceTreeVO;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

public interface DataSourceService extends IService<DataSource> {

    /**
     * 授权查询特定类型的数据源 必须指定数据源类型 根据数据源类型查询不同的授权明细表
     * @param dto
     * @return
     */
    List<DataSource> listSpecificDataSourceByUser(DataSourceQueryDTO dto);


    /**
     * 授权查询特定类型的数据源 必须指定数据源类型 根据数据源类型查询不同的授权明细表分页查询
     * 建模中心查询数据源
     * @param dto
     * @return
     */
    List<DataSource> modelCenterSpecificDataSourceByUser(DataSourceQueryDTO dto);

    /**
     * 数据源按类型统计数量
     * @return
     */
    Map<DataSourceTypeEnum, Integer> groupCount();

    /**
     * 关联数据源 结构树
     * @param user
     * @return
     */
    DataSourceTreeVO getBindMeteDataSourceTree(SysUser user, boolean readTable);

    /**
     * 新增数据集-数据库结构树
     * @param user
     * @return
     */
    DataSourceTreeVO getDataSetDBTree(SysUser user, boolean readTable);

    Connection getConnectionById(Long datasourceId);

    Connection getConnection(DataSource dataSource);

    /**
     * 根据数据源ID及表名获取ResultSet数据集
     * @param datasourceId 数据源ID
     * @param tableName    表名
     * @param condition    查询条件
     * @return
     */
    Map<String, AutoCloseable> getDataByCondition(Long datasourceId, String tableName, List<Map<String, String>> condition);

    DataSource enable(Long objId);

    DataSource disable(Long objId);

    List<DataSource> listDataSource(DataSourceQueryDTO dto);

    /**
     * @desc: 查询数据源数据
     * @author: wx
     * @date: 2023/9/12 11:44
     * @param: dto
     * @return:
     */
    DataSourceDataVO getDataSourceData(DataSourceDataQueryDTO dto);

}
