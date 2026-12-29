package com.ikas.ai.resourcecenter.module.dataset.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/8/14 14:29
 * @version: V1.0
 */
public enum DataSetSourceTypeEnum {
    JDBC, API, FILE;

    public static boolean isFile(String type) {
        return StringUtils.equals(FILE.name(), type);
    }

    public static boolean isFile(DataSetSourceTypeEnum typeEnum) {
        return FILE == typeEnum;
    }
}
