package com.ikas.ai.auth.service;

import com.alibaba.fastjson.JSONObject;

public interface RegisterService {
    void validateUserName(String username);

    void registerUserInfo(JSONObject json);
}
