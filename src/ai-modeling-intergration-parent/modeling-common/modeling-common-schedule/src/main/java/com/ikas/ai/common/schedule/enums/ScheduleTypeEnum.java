package com.ikas.ai.common.schedule.enums;

import lombok.Getter;

/**
 * @author: dbh
 */
@Getter
public enum ScheduleTypeEnum {
    NONE("无"),
    CRON("CRON"),
    FIX_RATE("固定速度");
    private String remark;

    ScheduleTypeEnum(String remark) {
        this.remark = remark;
    }
}
