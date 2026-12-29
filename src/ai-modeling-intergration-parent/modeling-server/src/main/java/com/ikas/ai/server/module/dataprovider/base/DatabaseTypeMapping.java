package com.ikas.ai.server.module.dataprovider.base;

import org.apache.calcite.sql.SqlDialect;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DatabaseTypeMapping {

    public static List<String> calciteBuildInDBTypes() {
        SqlDialect.DatabaseProduct[] values = SqlDialect.DatabaseProduct.values();
        return Arrays.stream(values).map(v -> v.name()).collect(Collectors.toList());
    }

}