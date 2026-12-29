package com.ikas.ai.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.auth.dao.LoginLogDao;
import com.ikas.ai.auth.model.LoginLog;
import com.ikas.ai.auth.service.LoginLogService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginLogServiceImpl extends ServiceImpl<LoginLogDao, LoginLog> implements LoginLogService {


    @Override
    public List<LoginLog> selectPage(LoginLog loginLog) {
        //加入条件
        QueryWrapper<LoginLog> entityWrapper = new QueryWrapper<>();
        entityWrapper.orderByDesc( "login_time");
        String status = loginLog.getStatus();
        if (!StringUtils.isEmpty(status)) {
            entityWrapper.eq("status", status);
        }
        List<LoginLog> list = list(entityWrapper);
        return list;
    }
}