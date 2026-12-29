package com.ikas.ai.server.module.dataprovider.base;

import lombok.Data;

import java.util.StringJoiner;

@Data
public class SqlExpression {

    private String arg;

    private String val;

    private SqlOperator operator;

    public SqlExpression(String arg, String val, SqlOperator operator) {
        this.arg = arg;
        this.val = val;
        this.operator = operator;
    }

    public String compile() {
        return new StringJoiner(" ", "( ", " )")
                .add(arg)
                .add(operator.getOperator())
                .add(val).toString();
    }
}
