package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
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
 * @desc: 按 Tag 绑定数据源
 * @author: wx
 * @date: 2024/4/15 14:14
 * @version: V1.0
 */
@Service("bindTagDSServiceImpl")
public class BindTagDSServiceImpl extends AbstractBindDSServiceImpl {

    public BindTagDSServiceImpl(MeteDao meteDao, RabbitTemplate rabbitTemplate) {
        super(meteDao, rabbitTemplate);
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
                .set(Mete::getColumnName, dto.getBindDataColumn())
                .set(Mete::getSourceStrategy, dto.getStrategy())
                .set(Mete::getTagField, dto.getBindTagName());
    }

    @Override
    public void checkParams(BindDatasourceDTO dto) {
        Assert.isFalse(StrUtil.hasBlank(dto.getBindTagName(), dto.getBindDataColumn()), () -> new RuntimeException("按标签绑定测点数据源异常：列名、标签不能为空"));
    }

    @Override
    public SourceStrategyEnum support() {
        return SourceStrategyEnum.TAG;
    }

}
