package com.ikas.ai.resourcecenter.module.datasource.enums;

import lombok.Getter;

/**
 * @desc: 运行状态枚举
 * @author: tanrenchao
 * @date: 2023/6/13 9:40
 * @version: V1.0
 */
@Getter
public enum RunningStatusEnum {
    wrong(0), normal(1);

    public int code;

    RunningStatusEnum(int code) {
        this.code = code;
    }
}
