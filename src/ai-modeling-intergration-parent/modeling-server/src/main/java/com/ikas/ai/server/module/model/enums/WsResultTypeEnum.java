package com.ikas.ai.server.module.model.enums;

/**
 * @author: xu.yi
 * @create time: 2023/12/11
 * @Description: TODO
 */
public enum WsResultTypeEnum {
    RESULT_TYPE(1,"结果类型"),
    RESULT_DATA(2,"结果数据");

    private Integer type;
    private String name;

    public Integer getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    WsResultTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

}
