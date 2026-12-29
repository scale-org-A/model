package com.ikas.ai.server.module.model.enums;

/**
 * 关联参数枚举
 *
 * @author lv.yi
 */
public enum BindParamEnum {

    /**
     * cpu核心数
     */
    CPU_CORE_NUM("CPU核心数"),

    /**
     * 内存
     */
    MEMORY("内存"),

    /**
     * 磁盘数
     */
    DISK_NUM("磁盘"),

    QPS("QPS"),

    ;

    private final String desc;

    public String getDesc() {
        return desc;
    }

    BindParamEnum(String desc) {
        this.desc = desc;
    }
}
