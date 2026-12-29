package com.ikas.ai.utils;
import com.ikas.ai.enums.NodeConfigSymbol;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @Description: 特殊字符串替换工具类
 * @Author: qi.yilai
 * @Date: 2023/2/17 14:51
 * @Version: 1.0.0
 **/
@Slf4j
public class CharacterReplaceUtils {

    /**
     * 开始占位符
     */
    public static final String PLACEHOLDER_PREFIX = "${";
    /**
     * 结束占位符
     */
    public static final String PLACEHOLDER_SUFFIX = "}";

    private static final String REVERSE_QUOTATION = "`";

    /**
     * 替换比较字符串
     *
     * @param content
     * @return
     */
    public static String replaceCompareCharacter(String content) {
        if (content.contains(NodeConfigSymbol.LT.getValue())) {
            content = content.replaceAll(NodeConfigSymbol.LT.getValue(), NodeConfigSymbol.LT.getSymbol());
        }
        if (content.contains(NodeConfigSymbol.LE.getValue())) {
            content = content.replaceAll(NodeConfigSymbol.LE.getValue(), NodeConfigSymbol.LE.getSymbol());
        }
        if (content.contains(NodeConfigSymbol.GT.getValue())) {
            content = content.replaceAll(NodeConfigSymbol.GT.getValue(), NodeConfigSymbol.GT.getSymbol());
        }
        if (content.contains(NodeConfigSymbol.GE.getValue())) {
            content = content.replaceAll(NodeConfigSymbol.GE.getValue(), NodeConfigSymbol.GE.getSymbol());
        }
        if (content.contains(NodeConfigSymbol.EQ.getValue())) {
            content = content.replaceAll(NodeConfigSymbol.EQ.getValue(), NodeConfigSymbol.EQ.getSymbol());
        }
        return content;
    }

    /**
     * 使用变量替换占位符
     *
     * @param text
     * @param parameter
     * @return
     */
    public static String resolvePlaceholders(String text, Map<String, Object> parameter) {
        if (parameter == null || StringUtils.isEmpty(text) || parameter.isEmpty()) {
            return text;
        }
        StringBuffer buf = new StringBuffer(text);
        int startIndex = buf.indexOf(PLACEHOLDER_PREFIX);
        while (startIndex != -1) {
            int endIndex = buf.indexOf(PLACEHOLDER_SUFFIX, startIndex + PLACEHOLDER_PREFIX.length());
            if (endIndex != -1) {
                String placeholder = buf.substring(startIndex + PLACEHOLDER_PREFIX.length(), endIndex);
                int nextIndex = endIndex + PLACEHOLDER_SUFFIX.length();
                Object propVal = parameter.get(placeholder);
                if (propVal != null) {
                    String propValString = propVal.toString();
                    buf.replace(startIndex, endIndex + PLACEHOLDER_SUFFIX.length(), propValString);
                    nextIndex = startIndex + propValString.length();
                } else {
                    log.error("Could not resolve placeholder '" + placeholder + "' in [" + text + "] ");
                }
                startIndex = buf.indexOf(PLACEHOLDER_PREFIX, nextIndex);
            } else {
                startIndex = -1;
            }
        }
        return buf.toString();
    }

    public static String removePlaceholders(String text) {
        StringBuffer buf = new StringBuffer(text);
        int startIndex = buf.indexOf(PLACEHOLDER_PREFIX);
        while (startIndex != -1) {
            int endIndex = buf.indexOf(PLACEHOLDER_SUFFIX, startIndex + PLACEHOLDER_PREFIX.length());
            if (endIndex != -1) {
                String placeholder = buf.substring(startIndex + PLACEHOLDER_PREFIX.length(), endIndex);
                int nextIndex = endIndex + PLACEHOLDER_SUFFIX.length();
                buf.replace(startIndex, nextIndex, REVERSE_QUOTATION + placeholder + REVERSE_QUOTATION);
                startIndex = buf.indexOf(PLACEHOLDER_PREFIX, nextIndex);
            } else {
                startIndex = -1;
            }
        }
        return buf.toString();
    }
}
