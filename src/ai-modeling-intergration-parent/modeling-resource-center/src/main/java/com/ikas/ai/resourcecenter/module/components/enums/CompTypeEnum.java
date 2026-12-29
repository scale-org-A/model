package com.ikas.ai.resourcecenter.module.components.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 组件类型枚举
 * @author wuyf
 * @date 2023/7/10 15:47
 */
@Getter
@AllArgsConstructor
public enum CompTypeEnum {
    //组件类型 0：内置，1：自定义
    IN_COMP(0, "内置"),
    CUSTOM_COMP(1, "自定义");
    private Integer val;
    private String desc;
}
