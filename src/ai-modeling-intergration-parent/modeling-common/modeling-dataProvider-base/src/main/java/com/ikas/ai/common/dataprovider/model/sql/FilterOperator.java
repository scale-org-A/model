
package com.ikas.ai.common.dataprovider.model.sql;

import com.ikas.ai.common.dataprovider.model.SingleTypedValue;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Arrays;

@Data
@EqualsAndHashCode(callSuper = true)
public class FilterOperator extends ColumnOperator {

    private AggregateOperator.SqlOperator aggOperator;

    private SqlOperator sqlOperator;

    private SingleTypedValue[] values;

    public enum SqlOperator {

        EQ, //EQUAL
        NE, //NOT EQUAL
        GT, //GREATER THAN
        LT, //LESS THAN
        GTE, //GREATER THAN OR EQUAL
        LTE, //LESS THAN OR EQUAL

        IN,
        NOT_IN,

        LIKE,
        PREFIX_LIKE,
        SUFFIX_LIKE,
        NOT_LIKE,
        PREFIX_NOT_LIKE,
        SUFFIX_NOT_LIKE,

        IS_NULL,
        NOT_NULL,

        BETWEEN,
        NOT_BETWEEN,
    }

    @Override
    public String toString() {
        return "FilterOperator{" +
                "column='" + getColumnKey() + '\'' +
                ", aggOperator=" + aggOperator +
                ", sqlOperator=" + sqlOperator +
                ", values=" + Arrays.toString(values) +
                '}';
    }
}