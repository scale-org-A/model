package com.ikas.ai.resourcecenter.module.mete.model;

import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;

/**
 *
 * @author: wang.qining
 * @date: 2023/6/28 10:47
 */
@Data
public class MeteDatasource extends BaseEntity<Long, MeteDatasource> {
    /**
     * 测点数据类型：火电、水电、电网
     */
    private String meteDataType;
    /**
     * 数据源ID
     */
    private Long datasourceId;
    /**
     * 表名
     */
    private String tableName;
}
