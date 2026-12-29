package com.ikas.ai.server.module.flow.utils;

public class LongParseUtil {

    public static boolean isLong(String str){
        try {
            Long.parseLong(str);
        } catch (Exception e){
            return false;
        }
        return true;
    }
}
