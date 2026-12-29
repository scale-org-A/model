package com.ikas.ai.common.dataprovider.model.sql;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunArg {

    private FunArgType type;

    private Object value;

}
