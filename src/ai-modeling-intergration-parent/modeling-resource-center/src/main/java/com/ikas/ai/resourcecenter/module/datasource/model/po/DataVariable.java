package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据变量实体类
 *
 * @author dbh
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_data_variable")
public class DataVariable extends BaseEntity<Long, DataVariable> {

    private Long orgId;

    private Long dataViewId;

    private String name;

    private String type;

    private String valueType;

    private Boolean encrypt;

    private String label;

    private String defaultValue;

    private Boolean expression;
}