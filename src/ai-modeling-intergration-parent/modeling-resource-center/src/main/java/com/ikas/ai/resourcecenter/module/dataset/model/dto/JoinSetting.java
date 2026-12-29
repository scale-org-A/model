package com.ikas.ai.resourcecenter.module.dataset.model.dto;

import com.ikas.dataprovider.script.JoinCondition;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/7/6 14:56
 * @version: V1.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JoinSetting {
    public final String separator = " = ";
    //连接条件
    private List<JoinCondition> joinConditions;
    //左数据源id
    private String leftDataSource;
    //右数据源id
    private String rightDataSource;
    //左数据库名
    private String leftDatabase;
    //右数据库名
    private String rightDatabase;
    //  JoinTypeEnum类型
    private String joinType;

//    public String buildSql() {
//        return new StringBuilder()
//                .append(JoinTypeEnum.transfer(joinType))
//                .append(rightTable)
//                .append(" on ")
//                .append(leftDatabase).append(".").append(leftTable).append(".").append(leftField)
//                .append(separator)
//                .append(rightDatabase).append(".").append(rightTable).append(".").append(rightField)
//                .toString();
//    }
}
