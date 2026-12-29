
package com.ikas.ai.common.dataprovider.model.sql;

import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

public abstract class ColumnOperator implements Operator {

    protected String[] column;

    public String getColumnKey() {
        if (column == null) {
            return null;
        }
        return String.join(".", column);
    }


    public String[] getColumnNames(boolean withDefaultColumnPrefix, String defaultColumnPrefix) {
        if (withDefaultColumnPrefix) {
            String[] names = new String[column.length + 1];
            names[0] = defaultColumnPrefix;
            return ArrayUtils.add(column, 0, defaultColumnPrefix);
        } else {
            return column;
        }
    }

    public void setColumn(String... column) {
        this.column = column;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ColumnOperator)) return false;
        ColumnOperator that = (ColumnOperator) o;
        return Arrays.equals(column, that.column);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(column);
    }
}
