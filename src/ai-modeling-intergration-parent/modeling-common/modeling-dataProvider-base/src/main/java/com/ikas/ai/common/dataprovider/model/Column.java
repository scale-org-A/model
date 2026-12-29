package com.ikas.ai.common.dataprovider.model;

import com.ikas.ai.common.dataprovider.enums.ValueType;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class Column implements Serializable {

    private String[] name;

    private ValueType type;

    private String fmt;

    private List<ForeignKey> foreignKeys;

    public Column() {
    }

    public Column(String[] name, ValueType type) {
        this.name = name;
        this.type = type;
    }


    public Column(String[] name, ValueType type, String fmt, List<ForeignKey> foreignKeys) {
        this.name = name;
        this.type = type;
        this.fmt = fmt;
        this.foreignKeys = foreignKeys;
    }

    public static Column of(ValueType type, String... names) {
        return new Column(names, type);
    }

    public String columnName() {
        return name[name.length - 1];
    }

    public String tableName() {
        if (name.length == 1) {
            return null;
        } else {
            return name[name.length - 2];
        }
    }

    public String columnKey() {
        return String.join(".", name);
    }

    public void setName(String... name) {
        this.name = name;
    }
}
