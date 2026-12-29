
package com.ikas.ai.common.dataprovider.model;

import com.ikas.ai.common.dataprovider.model.sql.Alias;
import com.ikas.ai.common.dataprovider.model.sql.ColumnOperator;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class SelectColumn extends ColumnOperator implements Alias {

    private String alias;

    public static SelectColumn of(String alias, String... names) {
        SelectColumn selectColumn = new SelectColumn();
        selectColumn.setAlias(alias);
        selectColumn.setColumn(names);
        return selectColumn;
    }



}
