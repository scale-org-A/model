package com.ikas.ai.server.module.dataprovider.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Date;

public class DateUtils {

    private static final String[] FMT = {"y", "M", "d", "H", "m", "s", "S"};

    public static String inferDateFormat(String src) {
        int fmtIdx = 0;
        boolean findMatch = false;
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < src.length(); i++) {
            char chr = src.charAt(i);
            if (Character.isDigit(chr)) {
                findMatch = true;
                stringBuilder.append(FMT[fmtIdx]);
            } else {
                if (findMatch) {
                    fmtIdx++;
                    findMatch = false;
                }
                stringBuilder.append(chr);
            }
            if (fmtIdx == FMT.length - 1 && i < src.length() - 1) {
                stringBuilder.append(src.substring(i + 1));
                break;
            }
        }
        return stringBuilder.toString();
    }

    public static boolean isDateFormat(String format) {
        return StringUtils.isNotBlank(format) && "yyyy-MM-dd".equalsIgnoreCase(format.trim());
    }

    public static boolean isDateTimeFormat(String format) {
        return StringUtils.isNotBlank(format) && "yyyy-MM-dd HH:mm:ss".equalsIgnoreCase(format.trim());
    }

    public static String withTimeString(String name) {
        return name + DateFormatUtils.format(new Date(), DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss.SSS"));
    }

}