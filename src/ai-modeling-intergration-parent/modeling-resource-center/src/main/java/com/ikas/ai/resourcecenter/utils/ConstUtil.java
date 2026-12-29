package com.ikas.ai.resourcecenter.utils;

import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

/**
 * @desc: 一些常用常量
 * @author: wx
 * @date: 2023/9/8 10:23
 * @version: V1.0
 */
public class ConstUtil {

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    public static final DateTimeFormatter DATE_TIME_FORMATTER2 = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * 验证是否符合数据库表名称
     */
    public static final Pattern TABLE_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

}
