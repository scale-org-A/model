
package com.ikas.ai.common.dataprovider.jdbc.script;

import lombok.Data;
import org.apache.calcite.sql.JoinType;

import java.util.List;

@Data
public class TableJoin {

    private String[] table;

    private String columns;

    private JoinType joinType;

    private List<JoinCondition> conditions;

}