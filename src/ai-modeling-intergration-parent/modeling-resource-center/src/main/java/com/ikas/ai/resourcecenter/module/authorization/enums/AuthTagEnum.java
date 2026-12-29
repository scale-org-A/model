package com.ikas.ai.resourcecenter.module.authorization.enums;

import com.ikas.ai.enums.BaseEnum;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum  AuthTagEnum implements BaseEnum<AuthTagEnum, String> {

    ORG("ORG","组织授权"),
    USER("USER","用户授权"),
    ROLE("ROLE","角色授权"),
    GROUP("GROUP","组授权"),
    PUBLIC("PUBLIC","公共授权");

    private String code;

    private String desc;

    @Override
    public String code() {
        return code;
    }

    @Override
    public String desc() {
        return desc;
    }

}
