package com.ikas.ai.common.dataprovider.jdbc.script;

import lombok.Data;

@Data
public class JoinCondition {

    private String[] left;

    private String[] right;

    public boolean isValid() {
        return left != null && left.length > 0 && right != null && right.length > 0;
    }

}
