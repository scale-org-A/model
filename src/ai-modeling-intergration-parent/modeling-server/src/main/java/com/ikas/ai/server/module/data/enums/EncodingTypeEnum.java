package com.ikas.ai.server.module.data.enums;

import java.util.Arrays;

/**
 * 数据集类型
 */
public enum EncodingTypeEnum {

    US_ASCII("US-ASCII", "US-ASCII"),
    ISO_8859_1("ISO-8859-1", "ISO-8859-1"),
    UTF_8("UTF-8", "UTF-8"),
    UTF_16BE("UTF-16BE", "UTF-16BE"),
    UTF_16LE("UTF-16LE", "UTF-16LE"),
    UTF_16("UTF-16", "UTF-16"),
    GBK("GBK", "GBK"),
    GB2312("GB2312", "GB2312"),
    ;

    EncodingTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private String code;

    private String desc;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }


    public static EncodingTypeEnum getEnumType(String code) {
        return Arrays.asList(EncodingTypeEnum.values()).stream()
                .filter(typeEnum -> typeEnum.getCode().equalsIgnoreCase(code))
                .findFirst().orElse(null);
    }
}
