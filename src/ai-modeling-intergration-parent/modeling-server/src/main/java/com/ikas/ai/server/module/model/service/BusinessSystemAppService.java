package com.ikas.ai.server.module.model.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.server.module.model.dao.BusinessSystemAppDao;
import com.ikas.ai.server.module.model.model.BusinessSystemApp;
import org.springframework.stereotype.Service;

/**
 * @author: wang.qining
 * @date: 2023/10/24 14:36
 */
@Service
public class BusinessSystemAppService extends ServiceImpl<BusinessSystemAppDao, BusinessSystemApp>
        implements IService<BusinessSystemApp> {
}
