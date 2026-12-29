package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ikas.ai.resourcecenter.config.RabbitMQConfig;
import com.ikas.ai.resourcecenter.module.datasource.enums.JdbcTypeEnum;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.DBInfoDTO;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.BindDatasourceDTO;
import com.ikas.ai.resourcecenter.module.mete.service.BindDatasourceService;
import lombok.AllArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;

import java.util.List;
import java.util.Objects;

/**
 * @desc: 数据源绑定服务
 * @author: wx
 * @date: 2024/4/15 15:33
 * @version: V1.0
 */
@AllArgsConstructor
public abstract class AbstractBindDSServiceImpl implements BindDatasourceService {

    private final MeteDao meteDao;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public void bindDatasource(DataSource ds, BindDatasourceDTO dto) {
        checkParams(dto);
        DBInfoDTO dbInfo = JdbcTypeEnum.getDBInfo(ds);
        if (dbInfo == null || StrUtil.isBlank(dbInfo.getDb())) {
            throw new RuntimeException("绑定数据源失败：未解析到具体的数据库名称");
        }
        //关联全部
        if (0 == dto.getBindType()) {
            bindByPlantStation(ds, dbInfo.getDb(), dto);
        } else {
            bindByMeteIds(ds, dbInfo.getDb(), dto);
        }
    }

    protected abstract LambdaUpdateWrapper<Mete> getBaseWrapper(DataSource ds, String databaseName, BindDatasourceDTO dto);

    private void bindByPlantStation(DataSource ds, String databaseName, BindDatasourceDTO dto) {
        LambdaUpdateWrapper<Mete> baseWrapper = getBaseWrapper(ds, databaseName, dto);
        baseWrapper.eq(Mete::getPlantStationId, dto.getPlantStationId());
        meteDao.update(null, baseWrapper);
        checkPlantStationDatapoint(dto.getPlantStationId());
    }

    private void checkPlantStationDatapoint(Long plantStationId) {
        int pageNum = 1;
        int pageSize = 3000;
        List<Object> ids;
        do {
            int offset = (pageNum - 1) * pageSize;
            ids = meteDao.selectObjs(new QueryWrapper<Mete>()
                    .select("id")
                    .eq("plant_station_id", plantStationId)
                    .last("LIMIT " + offset + ", " + pageSize));
            ids.forEach(id -> rabbitTemplate.convertAndSend(RabbitMQConfig.DATAPOINT_CHECK_EXCHANGE, RabbitMQConfig.DATAPOINT_CHECK_QUEUE, id));
            pageNum++;
        } while (ids.size() == pageSize);
    }

    private void bindByMeteIds(DataSource ds, String databaseName, BindDatasourceDTO dto) {
        if (CollUtil.isNotEmpty(dto.getMeteIds())) {
            LambdaUpdateWrapper<Mete> baseWrapper = getBaseWrapper(ds, databaseName, dto);
            baseWrapper.in(Mete::getId, dto.getMeteIds());
            meteDao.update(null, baseWrapper);
            dto.getMeteIds().forEach(id -> rabbitTemplate.convertAndSend(RabbitMQConfig.DATAPOINT_CHECK_EXCHANGE, RabbitMQConfig.DATAPOINT_CHECK_QUEUE, id));
        }
    }

}
