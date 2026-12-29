package com.ikas.ai.resourcecenter.module.datasource.enums;

import lombok.Getter;

/**
 * @desc: 是否启用枚举
 * @author: tanrenchao
 * @date: 2023/6/13 9:47
 * @version: V1.0
 */
@Getter
public enum OpenedEnum {
    notOpended(0), opened(1);

    public int code;

    OpenedEnum(int code) {
        this.code = code;
    }

    public static boolean isOpened(int code) {
        return opened.code == code;
    }

    public static boolean isNotOpened(int code) {
        return notOpended.code == code;
    }
}
