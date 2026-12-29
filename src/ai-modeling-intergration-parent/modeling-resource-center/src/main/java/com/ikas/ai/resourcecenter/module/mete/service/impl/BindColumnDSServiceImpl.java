package com.ikas.ai.resourcecenter.module.mete.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ikas.ai.resourcecenter.module.datasource.model.po.DataSource;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteDao;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.BindDatasourceDTO;
import com.ikas.constants.GlobalConstants;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

/**
 * @desc: 按列名绑定数据源
 * @author: wx
 * @date: 2024/4/15 15:42
 * @version: V1.0
 */
@Service("bindColumnDSServiceImpl")
public class BindColumnDSServiceImpl extends AbstractBindDSServiceImpl {

    public BindColumnDSServiceImpl(MeteDao meteDao, RabbitTemplate rabbitTemplate) {
        super(meteDao, rabbitTemplate);
    }

    @Override
    public void checkParams(BindDatasourceDTO dto) {

    }

    @Override
    public SourceStrategyEnum support() {
        return SourceStrategyEnum.COL;
    }

    @Override
    protected LambdaUpdateWrapper<Mete> getBaseWrapper(DataSource ds, String databaseName, BindDatasourceDTO dto) {
        return new LambdaUpdateWrapper<Mete>()
                .set(Mete::getState, GlobalConstants.STATUS_0)
                .set(Mete::getDatasourceId, ds.getId())
                .set(Mete::getDatasourceName, ds.getName())
                .set(Mete::getDatabaseName, databaseName)
                .set(Mete::getTableName, dto.getSelectTableName())
                .set(Mete::getTimeColumn, dto.getBindTimeColumn())
                .set(Mete::getSourceStrategy, dto.getStrategy());
    }
}
