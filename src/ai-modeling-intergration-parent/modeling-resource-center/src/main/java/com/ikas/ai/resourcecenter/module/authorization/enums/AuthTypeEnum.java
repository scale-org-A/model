package com.ikas.ai.resourcecenter.module.authorization.enums;

import com.ikas.ai.enums.BaseEnum;
import lombok.AllArgsConstructor;

/**
 * 数据库类型枚举
 * @author deng.baohui
 */
@AllArgsConstructor
public enum  AuthTypeEnum implements BaseEnum<AuthTypeEnum, String> {

    JDBC("JDBC","数据库"),
    API("API","API"),
    FILE("FILE","文件"),
    DIR("DIR","目录"),
    STREAM("STREAM","数据流"),
    MODEL("MODEL","模型"),
    COMPONENT("COMPONENT","组件"),
    TEMPLATE("TEMPLATE","模板"),
    DATASET("DATASET","数据集");

    private String code;

    private String desc;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String desc() {
        return desc;
    }

    /**
     * 枚举值转换成中文
     * @param name
     * @return
     */
    /*public static String nameCN(String name){
        String nameCN = "";
        AuthTypeEnum authTypeEnum = BaseEnum.of(AuthTypeEnum.class, name).get();
        switch (authTypeEnum){
            case API:
                nameCN = "API";
                break;
            case DIR:
                nameCN = "目录";
                break;
            case FILE:
                nameCN = "文件";
                break;
            case STREAM:
                nameCN = "数据流";
                break;
            case TEMPLATE:
                nameCN = "模板";
                break;
            case DATASET:
                nameCN = "数据集";
                break;
            case MODEL:
                nameCN = "模型";
                break;
            case DATASOURCE:
                nameCN = "数据库";
                break;
            case COMPONENT:
                nameCN = "组件";
                break;
        }
        return nameCN;
    }*/

}
