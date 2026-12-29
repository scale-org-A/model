package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.resourcecenter.module.datasource.enums.TableTypeEnum;
import com.ikas.ai.resourcecenter.module.mete.enums.SourceStrategyEnum;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @desc: 数据源绑定DTO
 * @author: wx
 * @date: 2024/4/15 10:16
 * @version: V1.0
 */
@Getter
@Setter
public class BindDatasourceDTO {

    /**
     * 厂站ID
     */
    @NotNull(message = "厂站ID不能为空")
    private Long plantStationId;

    /**
     * 数据源ID
     */
    @NotNull(message = "数据源ID不能为空")
    private Long datasourceId;

    /**
     * 测点ID
     */
    private List<Long> meteIds;

    /**
     * 已选择表名称
     */
    private String selectTableName;

    /**
     * 所选择表类型
     */
    private TableTypeEnum selectTableType;

    /**
     * 关联方式
     */
    @NotNull(message = "关联方式不能为空")
    private Integer bindType;

    /**
     * 关联策略
     */
    @NotNull(message = "关联策略不能为空")
    private SourceStrategyEnum strategy;

    /**
     * 关联时间列名
     */
    @NotBlank(message = "关联时间列不能为空")
    private String bindTimeColumn;

    /**
     * 关联数据列名
     */
    private String bindDataColumn;

    /**
     * 关联标签名
     */
    private String bindTagName;


}
