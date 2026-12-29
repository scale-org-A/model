package com.ikas.ai.common.dataprovider.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DataProviderConfigTemplate implements Serializable {

    private String type;

    private String name;

    private String displayName;

    private List<Attribute> attributes;

    @Data
    public static class Attribute implements Serializable {

        private String name;

        private String displayName;

        private boolean required;

        private boolean encrypt;

        private Object defaultValue;

        private String key;

        private String type;

        private String description;

        private List<Object> options;

        private List<Attribute> children;

    }


}
