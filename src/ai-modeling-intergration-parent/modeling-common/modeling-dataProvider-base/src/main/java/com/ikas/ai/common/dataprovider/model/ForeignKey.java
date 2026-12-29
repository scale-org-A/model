package com.ikas.ai.common.dataprovider.model;

import lombok.Data;

@Data
public class ForeignKey {

    private String database;

    private String table;

    private String column;

}