package com.ikas.ai.resourcecenter.module.mete.model.dto;

import com.ikas.ai.common.model.base.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author: wang.qining
 * @date: 2023/6/27 16:04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class MeteQueryDTO extends PageInfo {

    /**
     * 厂站ID
     */
    private Long plantStationId;

    /**
     * 模糊匹配字段
     */
    private String fuzzyMatch;

    /**
     * 测点编码
     */
    private String code;
    /**
     * 测点名称
     */
    private String name;
    /**
     * 机组类型以,分割
     */
    private String setTypes;
    /**
     * 专业类型以,分割
     */
    private String professions;

    private Long datasourceId;
    private String tableName;
    private String databaseName;

}
