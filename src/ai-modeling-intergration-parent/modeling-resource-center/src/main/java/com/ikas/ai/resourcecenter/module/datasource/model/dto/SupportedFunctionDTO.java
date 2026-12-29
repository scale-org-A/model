package com.ikas.ai.resourcecenter.module.datasource.model.dto;

import com.ikas.dataprovider.enums.StdSqlOperatorEnum;
import lombok.Data;

import java.util.Set;

/**
 * @author cui.haodong
 */
@Data
public class SupportedFunctionDTO {

    /**
     * 所有函数
     */
    private Set<StdSqlOperatorEnum> allEnumSet;

    /**
     * 字符串相关函数
     */
    private Set<StdSqlOperatorEnum> stringOperatorEnumSet;

    /**
     * 数学操作相关函数
     */
    private Set<StdSqlOperatorEnum> mathOperatorEnumSet;

    /**
     * 日期操作相关函数
     */
    private Set<StdSqlOperatorEnum> dateOperatorEnumSet;

    /**
     * 日期聚合操作相关函数
     */
    private Set<StdSqlOperatorEnum> dateAggregateOperatorEnumSet;

    /**
     * 逻辑操作相关函数
     */
    private Set<StdSqlOperatorEnum> logicOperatorEnumSet;

    /**
     * 聚合操作相关函数
     */
    private Set<StdSqlOperatorEnum> aggregateOperatorEnumSet;

    /**
     * 转换操作相关函数
     */
    private Set<StdSqlOperatorEnum> castOperatorEnumSet;

    /**
     * 其他作相关函数
     */
    private Set<StdSqlOperatorEnum> otherOperatorEnumSet;

}
