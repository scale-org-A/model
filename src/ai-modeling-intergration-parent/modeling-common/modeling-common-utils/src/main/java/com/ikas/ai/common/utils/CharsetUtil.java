package com.ikas.ai.common.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.CharsetDetector;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/10/16
 * @Description: TODO
 */
public class CharsetUtil {
    private static Charset[] DEFAULT_CHARSETS;
    private static Map<Charset, String> CHARSET_MAP;


    static {
        String[] names = {
                "UTF-8",
                "GBK",
                "GB2312",
                "GB18030",
                "UTF-16BE",
                "UTF-16LE",
                "UTF-16",
                "BIG5",
                "US-ASCII",
                "ISO-8859-1"};
        DEFAULT_CHARSETS = Convert.convert(Charset[].class, names);
        CHARSET_MAP = new HashMap<>();
        for (int i = 0; i < DEFAULT_CHARSETS.length; i++) {
            CHARSET_MAP.put(DEFAULT_CHARSETS[i], names[i]);
        }
    }

    public static String getCharset(MultipartFile file) throws IOException {
        Charset detect = CharsetDetector.detect(file.getInputStream());
        return CHARSET_MAP.get(detect);
    }

    public static void main(String[] args) {
        Charset[] defaultCharsets = CharsetUtil.DEFAULT_CHARSETS;
        for (int i = 0; i < defaultCharsets.length; i++) {
            System.out.println(defaultCharsets[i].name()+"--"+CHARSET_MAP.get(defaultCharsets[i]));
        }
    }
}