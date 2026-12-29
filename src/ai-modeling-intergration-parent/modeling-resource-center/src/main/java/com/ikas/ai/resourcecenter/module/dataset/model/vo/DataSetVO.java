package com.ikas.ai.resourcecenter.module.dataset.model.vo;

import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.FieldConfig;
import com.ikas.ai.resourcecenter.module.dataset.model.dto.JoinSetting;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSetFiles;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/5 18:03
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
public class DataSetVO {
    private Long id;
    private String name;
    private String descr;
    private String versionNo;
    private DataSetTypeEnum type;
    @ApiModelProperty(name = "数据集类型(来源),JDBC,API,FILE")
    private DataSetSourceTypeEnum sourceType;
    @ApiModelProperty(name = "数据源id")
    private Long sourceId;
    @ApiModelProperty(name = "主数据源id")
    private String mainDataSource;
    @ApiModelProperty(name = "主数据库")
    private String mainDatabase;
    @ApiModelProperty(name = "主表名称")
    private String mainTable;
    @ApiModelProperty(name = "表连接设置")
    private List<JoinSetting> joinSettings;
    @ApiModelProperty(name = "高级设置sql")
    private String superiorSetting;
    @ApiModelProperty(name = "字段配置")
    private List<FieldConfig> fieldConfigs;
    @ApiModelProperty(name = "当前数据集下的文件")
    private List<DataSetFiles> files;

    /**
     * sql配置暂存sql
     */
    private String tempSql;

    private String querySql;
}
