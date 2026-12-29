package com.ikas.ai.common.dataprovider.model.sql;


import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
public class AggregateOperator extends ColumnOperator implements Alias {

    private SqlOperator sqlOperator;

    private String alias;

    public enum SqlOperator implements Serializable {

        MIN,

        AVG,

        MAX,

        SUM,

        COUNT,

        COUNT_DISTINCT,
    }

    @Override
    public String toString() {
        return "AggregateOperator{" +
                "sqlOperator=" + sqlOperator +
                ", column='" + getColumnKey() + '\'' +
                '}';
    }
}
