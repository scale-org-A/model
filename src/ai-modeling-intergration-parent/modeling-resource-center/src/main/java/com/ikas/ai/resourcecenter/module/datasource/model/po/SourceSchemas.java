package com.ikas.ai.resourcecenter.module.datasource.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_data_source_schemas")
public class SourceSchemas extends BaseEntity<Long, SourceSchemas> {
    /**
     * 数据源id
     */
    @TableField(value = "source_id")
    private Long sourceId;

    /**
     * 数据表信息
     */
    @TableField(value = "`schemas`")
    private String schemas;

}
