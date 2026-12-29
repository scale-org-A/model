package com.ikas.ai.resourcecenter.module.dataset.model.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ikas.ai.common.model.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 17:43
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "t_data_set_files")
public class DataSetFiles extends BaseEntity<Long, DataSetFiles> {
    @TableField(value = "name")
    private String name;
    /**
     * 所属数据集id
     */
    @TableField(value = "data_set_id")
    private Long dataSetId;
    /**
     * 所属数据源ID
     */
    @TableField(value = "datasource_id")
    private Long datasourceId;
    /**
     * 数据源类型。FILE/DIR
     */
    @TableField(value = "datasource_type")
    private String datasourceType;
    @TableField(value = "version_id")
    private Long versionId;
    @TableField(value = "url")
    private String url;
    @TableField(value = "suffix")
    private String suffix;
    @TableField(value = "md5")
    private String md5;
}
