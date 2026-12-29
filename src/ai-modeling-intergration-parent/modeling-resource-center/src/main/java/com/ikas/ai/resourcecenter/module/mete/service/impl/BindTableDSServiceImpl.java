package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.lang.Assert;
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
 * @desc: 按表名称关联数据源
 * @author: wx
 * @date: 2024/4/15 11:38
 * @version: V1.0
 */
@Service("bindTableDSServiceImpl")
public class BindTableDSServiceImpl extends AbstractBindDSServiceImpl {

    public BindTableDSServiceImpl(MeteDao meteDao, RabbitTemplate rabbitTemplate) {
        super(meteDao, rabbitTemplate);
    }

    @Override
    public void checkParams(BindDatasourceDTO dto) {
        Assert.notBlank(dto.getBindDataColumn(), () -> new RuntimeException("按表名称绑定测点数据源异常：关联数据列名不能为空"));
    }

    @Override
    public SourceStrategyEnum support() {
        return SourceStrategyEnum.TABLE;
    }

    @Override
    protected LambdaUpdateWrapper<Mete> getBaseWrapper(DataSource ds, String databaseName, BindDatasourceDTO dto) {
        return new LambdaUpdateWrapper<Mete>()
                .set(Mete::getState, GlobalConstants.STATUS_0)
                .set(Mete::getDatasourceId, ds.getId())
                .set(Mete::getDatasourceName, ds.getName())
                .set(Mete::getDatabaseName, databaseName)
                .set(Mete::getTimeColumn, dto.getBindTimeColumn())
                .set(Mete::getColumnName, dto.getBindDataColumn())
                .set(Mete::getSourceStrategy, dto.getStrategy());
    }

}
