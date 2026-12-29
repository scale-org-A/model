package com.ikas.ai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ikas.ai.auth.model.LoginLog;

import java.util.List;

public interface LoginLogService extends IService<LoginLog> {
    List<LoginLog> selectPage(LoginLog loginLog);
}
