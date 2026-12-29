package com.ikas.ai.resourcecenter.module.dataset.model.dto;

import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetSourceTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.enums.DataSetTypeEnum;
import com.ikas.ai.resourcecenter.module.dataset.model.po.DataSetFiles;
import com.ikas.ai.resourcecenter.module.datasource.model.dto.TestExecuteParamDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 13:59
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DataSetSaveDTO {
    private Long id;
    private String name;
    private String descr;
    @ApiModelProperty(name = "是否生成新版本")
    private Boolean newVersion;
    @ApiModelProperty(name = "数据集类型,dataView,offlineSet,archivedSet")
    private DataSetTypeEnum type;
    @ApiModelProperty(name = "数据集来源,JDBC,API,FILE")
    private DataSetSourceTypeEnum sourceType;
    @ApiModelProperty(name = "主表名称")
    private String mainTable;
    @ApiModelProperty(name = "主数据库名")
    private String mainDatabase;
    @ApiModelProperty(name = "主数据源")
    private String mainDataSource;
    @ApiModelProperty(name = "表连接设置")
    private List<JoinSetting> joinSettings;
    @ApiModelProperty(name = "高级设置sql")
    private String superiorSetting;

    @ApiModelProperty(name = "字段配置")
    private List<FieldConfig> fieldConfigs;

    //    @ApiModelProperty("数据库类型的数据源id 此版本为单数据源")
//    private Long jdbcId;
//    @ApiModelProperty("API类型的数据源id")
//    private Long apiId;
    @ApiModelProperty(name = "所属数据源id(单数据源)")
    private Long sourceId;
    @ApiModelProperty(name = "当前数据集下的文件")
    private List<DataSetFiles> files;
    @ApiModelProperty(name = "增加的文件")
    private List<DataSetFiles> addFiles;
    @ApiModelProperty(name = "删除的文件")
    private List<DataSetFiles> removeFiles;

    /**
     * sql配置暂存sql
     */
    private String tempSql;

    private TestExecuteParamDTO testExecuteParamDTO;
}
