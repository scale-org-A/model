package com.ikas.ai.common.dataprovider.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class DataProviderInfo implements Serializable {

    private String type;

    private String name;

    @Override
    public String toString() {
        return "DataProviderInfo{" +
                "type='" + type + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}