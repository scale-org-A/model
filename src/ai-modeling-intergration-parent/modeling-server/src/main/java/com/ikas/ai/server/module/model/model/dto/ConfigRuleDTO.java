package com.ikas.ai.server.module.model.model.dto;

import com.ikas.ai.server.module.model.enums.ComparisonSymbolEnum;
import com.ikas.ai.server.module.model.enums.LogicalSymbolEnum;
import com.ikas.ai.server.module.model.enums.RuleLevelEnum;
import lombok.Data;

@Data
public class ConfigRuleDTO {

    private ComparisonSymbolEnum comparisonSymbol;

    private Integer value;

    private LogicalSymbolEnum logicalSymbol;

    private RuleLevelEnum ruleLevel;
}
