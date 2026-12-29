package com.ikas.ai.server.module.data.utils;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.CharsetDetector;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: xu.yi
 * @create time: 2023/10/16
 * @Description:
 */
public class CharsetUtil {
    private static Charset[] DEFAULT_CHARSETS;
    private static Map<Charset, String> CHARSET_MAP;


    static {
        String[] names = {
                "ASCII",
                "UTF-8",
                "GBK",
                "GB2312",
                "GB18030",
                "UTF-16BE",
                "UTF-16LE",
                "UTF-16",
                "UTF-32",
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
        Charset detect = CharsetDetector.detect(file.getInputStream(), DEFAULT_CHARSETS);
        return CHARSET_MAP.get(detect);
    }

    public static Charset getCharset(InputStream inputStream) throws IOException {
        Charset detect = CharsetDetector.detect(inputStream, DEFAULT_CHARSETS);
        return detect;
    }


}