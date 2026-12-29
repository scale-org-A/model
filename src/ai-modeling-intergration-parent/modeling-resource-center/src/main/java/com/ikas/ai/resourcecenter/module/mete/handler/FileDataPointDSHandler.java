package com.ikas.ai.resourcecenter.module.mete.handler;

import com.alibaba.fastjson.JSONObject;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.FileDataSource;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointOutQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/9/8 14:22
 * @version: V1.0
 */
@Component
public class FileDataPointDSHandler implements DataPointDSHandler {

    @Autowired
    private DBDataPointDSHandler handler;

    @Resource(name = "clickhouseDS")
    private DataSource clickhouseDS;

    @Override
    public DataPointDataVO query(Mete mete, DataSource dataSource, DataPointDataQueryDTO dto) {
        String tableName = getTableName(dataSource);
        mete.setTableName(tableName);
        return handler.query(mete, clickhouseDS, dto);
    }

    @Override
    public DataPointsDataVO query(List<Mete> metes, DataSource dataSource, DataPointDataQueryDTO dto) {
        String tableName = getTableName(dataSource);
        metes.forEach(mete -> mete.setTableName(tableName));
        return handler.query(metes, clickhouseDS, dto);
    }

    @Override
    public List<List<Object>> query(Mete mete, DataSource dataSource, DataPointOutQueryDTO dto) {
        String tableName = getTableName(dataSource);
        mete.setTableName(tableName);
        return handler.query(mete, clickhouseDS, dto);
    }

    @Override
    public DataPointVO count(Mete mete, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        String tableName = getTableName(dataSource);
        mete.setTableName(tableName);
        return handler.count(mete, clickhouseDS, startTime, endTime);
    }

    @Override
    public List<DataPointVO> count(List<Mete> metes, DataSource dataSource, LocalDateTime startTime, LocalDateTime endTime) {
        String tableName = getTableName(dataSource);
        metes.forEach(mete -> mete.setTableName(tableName));
        return handler.count(metes, clickhouseDS, startTime, endTime);
    }

    @Override
    public boolean checkDatasource(Mete mete, DataSource dataSource) {
        return handler.checkDatasource(mete, dataSource);
    }

    @Override
    public DataSourceTypeEnum support() {
        return DataSourceTypeEnum.FILE;
    }

    private String getTableName(DataSource dataSource) {
        FileDataSource config = JSONObject.parseObject(dataSource.getConfig(), FileDataSource.class);
        return config.getClusterTableName();
    }
}
