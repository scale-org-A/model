package com.ikas.ai.common.dataprovider.calcite.dialect;

import com.google.common.collect.ImmutableSet;
import com.ikas.ai.common.dataprovider.enums.StdSqlOperator;
import org.apache.calcite.sql.*;

import java.lang.reflect.Field;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

import static com.ikas.ai.common.dataprovider.enums.StdSqlOperator.*;


public interface SqlStdOperatorSupport {

    ConcurrentSkipListSet<StdSqlOperator> SUPPORTED = new ConcurrentSkipListSet<>(
            EnumSet.of(SUM, AVG, MAX, MIN, COUNT, DISTINCT,
                    ADD, SUBTRACT, MULTIPLY, DIVIDE, EQUALS, NOT_EQUALS, GREETER_THAN, GREETER_THAN_EQ, LESS_THAN, LESS_THAN_EQ));

    ConcurrentSkipListSet<StdSqlOperator> SPECIAL_FUNCTION = new ConcurrentSkipListSet<>();

    default boolean support(StdSqlOperator stdSqlOperator) {
        return SUPPORTED.contains(stdSqlOperator);
    }

    default Set<StdSqlOperator> supportedOperators() {
        return ImmutableSet.copyOf(SUPPORTED);
    }

    default Set<StdSqlOperator> unSupportedOperators() {
        EnumSet<StdSqlOperator> allFunctions = EnumSet.allOf(StdSqlOperator.class);
        allFunctions.removeAll(SUPPORTED);
        return allFunctions;
    }

    default boolean isStdSqlOperator(SqlCall sqlCall) {
        return StdSqlOperator.symbolOf(sqlCall.getOperator().getName()) != null;
    }

    boolean unparseStdSqlOperator(SqlWriter writer, SqlCall call, int leftPrec, int rightPrec);

    default void renameCallOperator(String newName, SqlCall call) {
        try {
            SqlOperator operator = call.getOperator();
            Field nameField = SqlOperator.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(operator, newName);
            if (operator instanceof SqlFunction) {
                Field sqlIdentifierField = SqlFunction.class.getDeclaredField("sqlIdentifier");
                sqlIdentifierField.setAccessible(true);
                SqlIdentifier sqlIdentifier = (SqlIdentifier)sqlIdentifierField.get(call.getOperator());
                sqlIdentifierField.set(operator,sqlIdentifier.setName(0, newName));
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

}
