package com.ikas.ai.resourcecenter.module.components.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审核状态枚举
 * @author wuyf
 * @date 2023/7/10 15:47
 */
@Getter
@AllArgsConstructor
public enum ReviewStatusEnum {
    //待审核0,审核通过1,审核不通过2
    UN_REVIEW(0, "待审核"),
    PASS_REVIEW(1, "审核通过"),
    FAIL_REVIEW(2, "审核不通过");
    private Integer val;
    private String desc;
}
