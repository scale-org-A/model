package com.ikas.ai.enums;

/**
 * @Description: 统一数据源支持的时间格式
 * @Author: qi.yilai
 * @Date: 2022/11/3 16:40
 * @Version: 1.0.0
 **/
public enum DateTimePatternEnum implements Pattern {

    YYYY_MM_DD_HH_MM_SS("yyyy-MM-dd HH:mm:ss"),

    YYYY_MM_DD_HH_MM_F("yyyy-MM-dd HH:mm"),

    YYYY_MM_DD_HH_MM_SS_SSS("yyyy-MM-dd HH:mm:ss.SSS"),

    YYYY_MM_DD("yyyy-MM-dd"),

    YYYY_M_D("yyyy-M-d"),

    YYYY_M_D_H_M("yyyy-M-d H:m"),

    YYYY_M_D_H_M_S("yyyy-M-d H:m:s"),

    YYYY_MM_DD_HH_MM_CN("yyyy年MM月dd日 HH时mm分"),

    YYYY_M_D_H_M_CN("yyyy年M月d日 H时m分"),

    YYYY_MM_DD_HH_MM_SS_CN("yyyy年MM月dd日 HH时mm分ss秒"),

    YYYY_M_D_H_M_S_CN("yyyy年M月d日 H时m分s秒"),

    YYYY_MM_DD_HH_MM_SS_SSS_CN("yyyy年MM月dd日 HH时mm分ss秒SSS毫秒"),

    YYYY_MM_DD_HH_MM_SS_F("yyyy/MM/dd HH:mm:ss"),

    YYYY_M_D_H_M_S_F("yyyy/M/d H:m:s"),

    YYYY_MM_DD_HH_MM("yyyy/MM/dd HH:mm"),

    YYYY_M_D_H_M_1("yyyy/M/d H:m"),

    YYYY_MM_DD_ZONE("yyyy/MM/dd Z"),

    YYYY_MM_DD_1("yyyy/MM/dd"),

    YYYY_M_D_2("yyyy/M/d"),

    YYYY_M_D_CN("yyyy年M月d日"),

    YYYY_MM_DD_CN("yyyy年MM月dd日");

    private String pattern;

    DateTimePatternEnum(String pattern) {
        this.pattern = pattern;
    }

    public String getPattern() {
        return pattern;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }
}
