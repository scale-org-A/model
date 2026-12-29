package com.ikas.ai.server.module.flow.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.flow.dao.AppFinishLogDao;
import com.ikas.ai.server.module.flow.model.AppFinishLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author: xu.yi
 * @create time: 2024/1/8
 * @Description: 记录应用执行完成状态信息的服务类
 */
@Service
@Slf4j
public class AppFinishLogService extends ServiceImpl<AppFinishLogDao, AppFinishLog> {
}