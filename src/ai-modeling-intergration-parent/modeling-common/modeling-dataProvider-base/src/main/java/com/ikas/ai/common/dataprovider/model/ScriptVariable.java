
package com.ikas.ai.common.dataprovider.model;

import com.ikas.ai.common.dataprovider.consts.Const;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.enums.VariableTypeEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
public class ScriptVariable extends TypedValue {

    private String name;

    private VariableTypeEnum type;

    private Set<String> values;

    private String nameWithQuote;

    private boolean expression;

    // Permission variable valid flag, which is false when executed by the organization owner
    private boolean disabled;

    private String format;

    @Override
    public String toString() {
        if (values == null) {
            return "";
        }
        return String.join(",", values);
    }

    public ScriptVariable() {
    }

    public ScriptVariable(String name, VariableTypeEnum type, ValueType valueType, Set<String> values, boolean expression) {
        this.name = name;
        this.type = type;
        this.values = values;
        this.valueType = valueType;
        this.expression = expression;
    }

    public String getNameWithQuote() {
        if (nameWithQuote != null) {
            return nameWithQuote;
        }
        nameWithQuote = StringUtils.prependIfMissing(name, Const.DEFAULT_VARIABLE_QUOTE);
        nameWithQuote = StringUtils.appendIfMissing(nameWithQuote, Const.DEFAULT_VARIABLE_QUOTE);
        return nameWithQuote;
    }

    public String valueToString() {
        if (CollectionUtils.isEmpty(values)) {
            return "";
        }
        return String.join(",", values);
    }
}