package com.ikas.ai.resourcecenter.module.datasource.enums;

/**
 * @desc:
 * @author: tanrenchao
 * @date: 2023/6/13 15:19
 * @version: V1.0
 */
public enum DefaultSortEnum {
    CREATE_TIME_DESC("create_time desc");;

    public final String sort;

    DefaultSortEnum(String sort) {
        this.sort = sort;
    }
}
