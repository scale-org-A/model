
package com.ikas.ai.common.dataprovider.jdbc;

import com.ikas.ai.common.dataprovider.jdbc.script.ReplacementPair;
import com.ikas.ai.common.dataprovider.jdbc.script.VariablePlaceholder;
import com.ikas.ai.common.dataprovider.model.ScriptVariable;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.SqlIdentifier;

public class SimpleVariablePlaceholder extends VariablePlaceholder {

    private ScriptVariable variable;

    private SqlIdentifier identifier;

    public SimpleVariablePlaceholder(ScriptVariable variable, SqlDialect sqlDialect, String originalSqlFragment) {
        super(null, sqlDialect, null, originalSqlFragment);
        this.variable = variable;
    }

    @Override
    public ReplacementPair replacementPair() {
        if (variable == null) {
            return new ReplacementPair(originalSqlFragment, originalSqlFragment);
        }
        return new ReplacementPair(originalSqlFragment, formatValue(variable));
    }

    @Override
    public int getStartPos() {
        return Integer.MAX_VALUE;
    }
}
