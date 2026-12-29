package com.ikas.ai.resourcecenter.module.datasource.enums;

/**
 * @desc: 数据源类型
 * @author: tanrenchao
 * @date: 2023/6/29 10:24
 * @version: V1.0
 */
public enum DataSourceTypeEnum {
    //数据库
    JDBC,
    //API
    API,
    //文件导入
    FILE,
    //目录导入
    DIR,
    //数据流
    STREAM,
    HTTP;

    public static boolean isStreamType(DataSourceTypeEnum typeEnum) {
        return STREAM == typeEnum;
    }

    public static boolean isDirType(DataSourceTypeEnum typeEnum) {
        return DIR == typeEnum;
    }
}
