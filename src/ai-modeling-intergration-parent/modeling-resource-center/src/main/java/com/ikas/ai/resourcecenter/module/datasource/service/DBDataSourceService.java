package com.ikas.ai.resourcecenter.module.datasource.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.resourcecenter.common.pojo.TreeNodeVO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceParamDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DataSourceQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.STableTagQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TableQueryDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.Driver;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.ColumnVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.STableTagInfoVO;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.TableInfoVO;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/8 16:55
 * @version: V1.0
 */
public interface DBDataSourceService extends IService<DataSource> {

    List<DataSource> listSources(DataSourceQueryDTO dto);

    List<DataSource> searchSources(DataSourceQueryDTO dto);

    DataSourceVO<JSONObject> findDataSource(Long objId);

    DataSource saveDataSource(DataSourceParamDTO dto);

    DataSource deleteDataSource(Long objId);

    DataSource updateDataSource(DataSourceParamDTO dto);

    void delete(List<Long> ids);

    /**
     * 测试连接
     */
    void testConnection();

    /**
     *
     * @param objId 资源id
     * @param authType 授权类型
     * @return 被测点管理使用，已被授权给XXX 或者空
     */
    String checkAuth(Long objId, String authType);

    /**
     * 获取数据库类型数据源树
     * @return
     * @author: wx
     */
    List<TreeNodeVO> getDBTree(String key);

    /**
     * 获取数据源下表名称
     * @param dto
     * @return
     * @author: wx
     */
    List<TableInfoVO> getDSTable(TableQueryDTO dto);


    /**
     * 获取表字段名
     * @param datasourceId
     * @param tableName
     * @return
     * @author: wx
     */
    List<ColumnVO> getTableTitle(Long datasourceId, String tableName);

    /**
     * 获取超级表标签字段信息
     * @param dto
     * @return
     * @author: wx
     */
    List<STableTagInfoVO> getSTableTags(STableTagQueryDTO dto);

    Driver selectOne(String dbName);
}
