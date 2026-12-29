package com.ikas.ai.resourcecenter.module.datasource.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.constant.GlobalConstants;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.datasource.dao.DataSourceDAO;
import com.ikas.ai.resourcecenter.module.datasource.enums.DataSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.OpenedEnum;
import com.ikas.ai.resourcecenter.module.datasource.enums.RunningStatusEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.StreamDataSourceDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.po.StreamDataSource;
import com.ikas.ai.resourcecenter.module.datasource.model.vo.DataSourceVO;
import com.ikas.ai.resourcecenter.module.datasource.service.StreamDataSourceService;
import com.ikas.ai.resourcecenter.module.datasource.util.DSUtil;
import com.ikas.ai.resourcecenter.module.mete.service.MeteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @desc: TODO
 * @author: wx
 * @date: 2023/7/20 17:22
 * @version: V1.0
 */
@Service
public class StreamDataSourceServiceImpl extends ServiceImpl<DataSourceDAO, DataSource> implements StreamDataSourceService {
    private static final Logger logger = LoggerFactory.getLogger(StreamDataSourceServiceImpl.class);
    @Autowired
    private MeteService meteService;

    @Override
    public DataSourceVO<StreamDataSource> addStreamDataSource(StreamDataSourceDTO dto) {
        DataSource dataSource = new DataSource();
        BeanUtils.copyProperties(dto, dataSource);
        StreamDataSource config = new StreamDataSource();
        config.setUrl(dto.getUrl());
        config.setMethod(dto.getMethod());
        dataSource.setConfig(JSONObject.toJSONString(config));
        dataSource.setType(DataSourceTypeEnum.STREAM);
        save(dataSource);
        return trans(dataSource, config);
    }

    @Override
    @DSTransactional
    public DataSourceVO<StreamDataSource> deleteStreamDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("删除Stream数据源不存在");
        }
        if (Objects.nonNull(dataSource.getUseState()) && OpenedEnum.isOpened(dataSource.getUseState())) {
            throw new BusinessException("数据流启用中，无法删除！！！");
        }

        // 删除权限表关联信息
        DSUtil.removeDSAuthorization(id);

        logger.info("删除Stream数据源：{}", JSONObject.toJSONString(dataSource));
        removeById(id);
        //取消测点关联
        meteService.cancelAssociate(id);
        return trans(dataSource);
    }

    @Override
    public DataSourceVO<StreamDataSource> updateStreamDataSource(StreamDataSourceDTO dto) {
        DataSource dataSource = getById(dto.getId());
        if (dataSource == null) {
            throw new BusinessException("修改Stream数据源不存在");
        }
        String oldDataSource = JSONObject.toJSONString(dataSource);
        BeanUtils.copyProperties(dto, dataSource);

        StreamDataSource config = new StreamDataSource();
        config.setUrl(dto.getUrl());
        config.setMethod(dto.getMethod());
        dataSource.setConfig(JSONObject.toJSONString(config));

        String newDataSource = JSONObject.toJSONString(dataSource);
        logger.info("修改Stream数据源：{} --> {}", oldDataSource, newDataSource);
        updateById(dataSource);
        return trans(dataSource, config);
    }

    @Override
    public DataSourceVO<StreamDataSource> getStreamDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("查看的Stream数据源不存在");
        }
        return trans(dataSource);
    }

    @Override
    @DSTransactional
    public void checkStreamDataSource(int shardIndex, int shardTotal) {
        // SQL未走索引，数据量大了需优化
        List<DataSource> list = list(new QueryWrapper<DataSource>()
                .select("id", "config")
                .eq("`id` % " + shardTotal, shardIndex)
                .eq("`type`", DataSourceTypeEnum.STREAM.name())
                .eq("`use_state`", GlobalConstants.STATUS_1));

        // 检查API状态
        List<Long> wrongIds = new ArrayList<>();
        List<Long> normalIds = new ArrayList<>();
        list.parallelStream().forEach(i -> {
            DataSourceVO<StreamDataSource> vo = trans(i);
            StreamDataSource config = vo.getConfig();
            if (DSUtil.checkUrlAvailability(config.getUrl(), config.getMethod())) {
                normalIds.add(i.getId());
            } else {
                wrongIds.add(i.getId());
            }
        });

        // 修改Stream数据源状态
        if (CollUtil.isNotEmpty(wrongIds)) {
            update(new LambdaUpdateWrapper<DataSource>().in(DataSource::getId, wrongIds).set(DataSource::getLinkState, RunningStatusEnum.wrong.code));
        }
        if (CollUtil.isNotEmpty(normalIds)) {
            update(new LambdaUpdateWrapper<DataSource>().in(DataSource::getId, normalIds).set(DataSource::getLinkState, RunningStatusEnum.normal.code));
        }
    }

    @Override
    public boolean checkStreamDataSource(Long id) {
        DataSource dataSource = getById(id);
        if (dataSource == null) {
            throw new BusinessException("访问Stream数据源不存在");
        }
        if (dataSource.getType() != DataSourceTypeEnum.STREAM) {
            throw new BusinessException("访问数据源不是Stream类型");
        }
        DataSourceVO<StreamDataSource> vo = trans(dataSource);
        StreamDataSource config = vo.getConfig();
        return DSUtil.checkUrlAvailability(config.getUrl(), config.getMethod());
    }

    private DataSourceVO<StreamDataSource> trans(DataSource dataSource) {
        StreamDataSource config = JSONObject.parseObject(dataSource.getConfig(), StreamDataSource.class);
        return trans(dataSource, config);
    }

    private DataSourceVO<StreamDataSource> trans(DataSource dataSource, StreamDataSource fileDataSource) {
        DataSourceVO<StreamDataSource> dsVO = new DataSourceVO<>();
        BeanUtils.copyProperties(dataSource, dsVO);
        dsVO.setId(dataSource.getId());
        dsVO.setConfig(fileDataSource);
        return dsVO;
    }
}
